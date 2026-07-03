package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.*;
import com.poemaster.entity.level.LevelExam;
import com.poemaster.entity.level.LevelTextbook;
import com.poemaster.entity.level.QuestionBank;
import com.poemaster.entity.user.User;
import com.poemaster.enums.QuestionType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.level.LevelExamMapper;
import com.poemaster.mapper.level.LevelTextbookMapper;
import com.poemaster.mapper.level.QuestionBankMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.level.LevelService;
import com.poemaster.service.level.WrongBookService;
import com.poemaster.service.level.strategy.ExamQuestionStrategy;
import com.poemaster.service.level.strategy.InternationalQuestionStrategy;
import com.poemaster.service.level.strategy.ProfessionalQuestionStrategy;
import com.poemaster.service.poetry.AiReviewService;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {

    private static final int QUESTIONS_PER_EXAM = 10;
    private static final int POINTS_PER_QUESTION = 10;

    private static final double PASS_RATE_PROFESSIONAL = 0.85;
    private static final double PASS_RATE_INTERNATIONAL = 0.70;
    private static final int MAX_LEVEL_PROFESSIONAL = 10;
    private static final int MAX_LEVEL_INTERNATIONAL = 10;

    private static final String EXAM_QUESTIONS_KEY = "level:exam:%s:questions";
    private static final String EXAM_USER_KEY = "level:exam:%s:user";
    private static final long EXAM_CACHE_TTL_HOURS = 2;

    private final LevelExamMapper levelExamMapper;
    private final QuestionBankMapper questionBankMapper;
    private final LevelTextbookMapper levelTextbookMapper;
    private final UserMapper userMapper;
    private final WrongBookService wrongBookService;
    private final RedisCacheHelper redisCacheHelper;
    private final ObjectMapper objectMapper;
    private final AiReviewService aiReviewService;
    private final ProfessionalQuestionStrategy professionalStrategy;
    private final InternationalQuestionStrategy internationalStrategy;

    @Override
    public ExamStartResponse startExam(Long userId, Integer level, String levelType) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        int currentLevel = getCurrentLevelByType(user, levelType);
        int maxLevel = "international".equals(levelType) ? MAX_LEVEL_INTERNATIONAL : MAX_LEVEL_PROFESSIONAL;
        if (level > maxLevel) {
            throw new BusinessException("当前版本最高支持L" + maxLevel + "等级");
        }
        if (level != currentLevel + 1) {
            throw new BusinessException("只能逐级考试");
        }

        List<LevelExam> ongoing = levelExamMapper.selectList(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .eq(LevelExam::getStatus, "ONGOING")
                        .eq(LevelExam::getDeleted, 0));
        if (!ongoing.isEmpty()) {
            for (LevelExam oldExam : ongoing) {
                oldExam.setStatus("CANCELLED");
                oldExam.setFinishedAt(LocalDateTime.now());
                levelExamMapper.updateById(oldExam);
                redisCacheHelper.delete(EXAM_QUESTIONS_KEY.formatted(oldExam.getId()));
                redisCacheHelper.delete(EXAM_USER_KEY.formatted(oldExam.getId()));
            }
        }

        List<QuestionBank> all = questionBankMapper.selectList(
                new LambdaQueryWrapper<QuestionBank>()
                        .eq(QuestionBank::getLevel, level)
                        .eq(QuestionBank::getLevelType, levelType)
                        .eq(QuestionBank::getDeleted, 0));
        if (all.size() < QUESTIONS_PER_EXAM) {
            throw new BusinessException("题库题目不足，无法开始考试");
        }

        LevelExam exam = new LevelExam();
        exam.setUserId(userId);
        exam.setLevel(level);
        exam.setLevelType(levelType);
        exam.setStatus("ONGOING");
        double passRate = "international".equals(levelType) ? PASS_RATE_INTERNATIONAL : PASS_RATE_PROFESSIONAL;
        exam.setPassingScore((int) (QUESTIONS_PER_EXAM * POINTS_PER_QUESTION * passRate));
        exam.setStartedAt(LocalDateTime.now());
        levelExamMapper.insert(exam);

        ExamQuestionStrategy strategy = "international".equals(levelType)
                ? internationalStrategy : professionalStrategy;
        List<QuestionBank> questions = strategy.selectQuestions(all, level, QUESTIONS_PER_EXAM);

        redisCacheHelper.setList(EXAM_QUESTIONS_KEY.formatted(exam.getId()), questions,
                EXAM_CACHE_TTL_HOURS, TimeUnit.HOURS);
        redisCacheHelper.set(EXAM_USER_KEY.formatted(exam.getId()), String.valueOf(userId),
                EXAM_CACHE_TTL_HOURS, TimeUnit.HOURS);

        ExamStartResponse response = new ExamStartResponse();
        response.setExamId(exam.getId());
        response.setLevel(level);
        response.setLevelType(levelType);
        response.setQuestions(questions.stream().map(this::convertQuestion).toList());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamResultResponse submitExam(Long userId, Long examId, ExamSubmitRequest request) {
        String cachedUserIdStr = redisCacheHelper.get(EXAM_USER_KEY.formatted(examId));
        if (cachedUserIdStr == null || !cachedUserIdStr.equals(String.valueOf(userId))) {
            throw new BusinessException(403, "无权提交该考试");
        }

        LevelExam exam = levelExamMapper.selectById(examId);
        if (exam == null || !"ONGOING".equals(exam.getStatus())) {
            throw new BusinessException("考试不存在或已结束");
        }

        List<QuestionBank> questions = redisCacheHelper.getList(
                EXAM_QUESTIONS_KEY.formatted(examId), QuestionBank.class);
        if (questions == null) {
            throw new BusinessException("考试数据已过期");
        }

        int score = calculateExamScore(questions, request.getAnswers());

        boolean passed = score >= exam.getPassingScore();
        exam.setTotalScore(score);
        exam.setStatus(passed ? "PASSED" : "FAILED");
        exam.setFinishedAt(LocalDateTime.now());
        levelExamMapper.updateById(exam);

        recordWrongAnswers(userId, questions, request.getAnswers());

        if (passed) {
            User user = userMapper.selectById(userId);
            updateUserLevelByType(user, exam.getLevelType(), exam.getLevel());
            user.setLevel(exam.getLevel());
            user.setLevelType(exam.getLevelType());
            user.setTotalPoints((user.getTotalPoints() == null ? 0 : user.getTotalPoints()) + score);
            userMapper.updateById(user);
        }

        redisCacheHelper.delete(EXAM_QUESTIONS_KEY.formatted(examId));
        redisCacheHelper.delete(EXAM_USER_KEY.formatted(examId));

        ExamResultResponse response = new ExamResultResponse();
        response.setExamId(examId);
        response.setLevel(exam.getLevel());
        response.setLevelType(exam.getLevelType());
        response.setTotalScore(score);
        response.setMaxScore(QUESTIONS_PER_EXAM * POINTS_PER_QUESTION);
        response.setPassed(passed);
        response.setFinishedAt(exam.getFinishedAt());
        return response;
    }

    @Override
    public LevelProfileResponse getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String activeType = user.getLevelType() != null ? user.getLevelType() : "professional";
        int activeLevel = getCurrentLevelByType(user, activeType);
        int maxLevel = "international".equals(activeType) ? MAX_LEVEL_INTERNATIONAL : MAX_LEVEL_PROFESSIONAL;

        long totalExams = levelExamMapper.selectCount(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .eq(LevelExam::getLevelType, activeType)
                        .ne(LevelExam::getStatus, "ONGOING")
                        .eq(LevelExam::getDeleted, 0));
        long passedExams = levelExamMapper.selectCount(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .eq(LevelExam::getLevelType, activeType)
                        .eq(LevelExam::getStatus, "PASSED")
                        .eq(LevelExam::getDeleted, 0));

        LevelProfileResponse response = new LevelProfileResponse();
        response.setProfessionalLevel(user.getProfessionalLevel() != null ? user.getProfessionalLevel() : 1);
        response.setInternationalLevel(user.getInternationalLevel() != null ? user.getInternationalLevel() : 1);
        response.setCurrentLevel(activeLevel);
        response.setLevelType(activeType);
        response.setTotalPoints(user.getTotalPoints());
        response.setNextLevelProgress(calculateProgress(activeLevel, maxLevel));
        response.setTotalExams((int) totalExams);
        response.setPassedExams((int) passedExams);
        return response;
    }

    // ================== 私有工具方法 ==================

    private int getCurrentLevelByType(User user, String levelType) {
        if ("international".equals(levelType)) {
            return user.getInternationalLevel() != null ? user.getInternationalLevel() : 0;
        }
        return user.getProfessionalLevel() != null ? user.getProfessionalLevel() : 0;
    }

    private void updateUserLevelByType(User user, String levelType, Integer newLevel) {
        if ("international".equals(levelType)) {
            Integer current = user.getInternationalLevel();
            if (current == null || newLevel > current) {
                user.setInternationalLevel(newLevel);
            }
        } else {
            Integer current = user.getProfessionalLevel();
            if (current == null || newLevel > current) {
                user.setProfessionalLevel(newLevel);
            }
        }
    }

    private ExamQuestionResponse convertQuestion(QuestionBank q) {
        ExamQuestionResponse r = new ExamQuestionResponse();
        r.setQuestionId(q.getId());
        r.setQuestionType(q.getQuestionType());
        r.setContent(q.getContent());
        r.setAnswer(q.getAnswer());
        parseOptions(q, r);
        return r;
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private void parseOptions(QuestionBank q, ExamQuestionResponse r) {
        if (q.getOptions() == null || q.getOptions().isBlank()) {
            return;
        }
        try {
            Object parsed = objectMapper.readValue(q.getOptions(), Object.class);
            if (parsed instanceof List) {
                r.setOptions(toStringList((List<?>) parsed));
            } else if (parsed instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) parsed;
                extractList(map, "left", r::setOptions);
                extractList(map, "right", r::setExtraOptions);
                extractList(map, "characters", r::setOptions);
                extractList(map, "candidates", r::setExtraOptions);
                extractList(map, "lines", r::setOptions);
                extractList(map, "keywords", r::setExtraOptions);
                extractList(map, "options", r::setOptions);
                extractList(map, "extraOptions", r::setExtraOptions);
            }
        } catch (Exception e) {
            // 兼容旧数据：逗号分隔字符串
            r.setOptions(List.of(q.getOptions().split(",")));
        }
    }

    private void extractList(Map<String, Object> map, String key, java.util.function.Consumer<List<String>> setter) {
        Object value = map.get(key);
        if (value instanceof List) {
            setter.accept(toStringList((List<?>) value));
        }
    }

    private List<String> toStringList(List<?> list) {
        return list.stream().map(Object::toString).toList();
    }

    private int calculateExamScore(List<QuestionBank> questions, Map<Long, String> answers) {
        int score = 0;
        for (QuestionBank q : questions) {
            if (isCorrectAnswer(q, answers)) {
                score += POINTS_PER_QUESTION;
            }
        }
        return score;
    }

    private boolean isCorrectAnswer(QuestionBank q, Map<Long, String> answers) {
        String userAnswer = answers != null ? answers.get(q.getId()) : null;
        if (userAnswer == null || userAnswer.isBlank()) {
            return false;
        }
        QuestionType type = QuestionType.fromCode(q.getQuestionType());
        if (type == null) {
            type = QuestionType.CHOICE;
        }
        return evaluateByType(type, userAnswer, q);
    }

    private boolean evaluateByType(QuestionType type, String userAnswer, QuestionBank q) {
        return switch (type) {
            case CHOICE -> evaluateChoice(userAnswer, q.getAnswer());
            case MATCH -> evaluateMatch(userAnswer, q.getAnswer());
            case PINYIN -> evaluatePinyin(userAnswer, q.getAnswer());
            case TRANSLATION -> evaluateTranslation(userAnswer, q.getAnswer());
            case FILL_BLANK -> evaluateFillBlank(userAnswer, q.getAnswer());
            case RECITE -> evaluateRecite(userAnswer, q.getAnswer());
            case APPRECIATION -> evaluateAppreciation(userAnswer, q.getAnswer());
            case CREATION -> evaluateCreation(userAnswer, q.getContent());
        };
    }

    private boolean evaluateChoice(String userAnswer, String correctAnswer) {
        return userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private boolean evaluateMatch(String userAnswer, String correctAnswer) {
        Map<String, String> correct = objectMapper.readValue(correctAnswer, Map.class);
        Map<String, String> user = objectMapper.readValue(userAnswer, Map.class);
        return correct.equals(user);
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private boolean evaluatePinyin(String userAnswer, String correctAnswer) {
        List<String> correct = objectMapper.readValue(correctAnswer, List.class);
        List<String> user = objectMapper.readValue(userAnswer, List.class);
        if (correct.size() != user.size()) {
            return false;
        }
        for (int i = 0; i < correct.size(); i++) {
            String c = stripTone(correct.get(i));
            String u = stripTone(user.get(i));
            if (!c.equalsIgnoreCase(u)) {
                return false;
            }
        }
        return true;
    }

    private String stripTone(String pinyin) {
        return pinyin.replaceAll("[0-4]", "").replaceAll("[āáǎà]", "a")
                .replaceAll("[ēéěè]", "e").replaceAll("[īíǐì]", "i")
                .replaceAll("[ōóǒò]", "o").replaceAll("[ūúǔù]", "u")
                .replaceAll("[ǖǘǚǜ]", "ü");
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private boolean evaluateTranslation(String userAnswer, String correctAnswer) {
        List<String> keywords = objectMapper.readValue(correctAnswer, List.class);
        String lower = userAnswer.toLowerCase();
        long matched = keywords.stream().filter(lower::contains).count();
        return matched >= (keywords.size() + 1) / 2;
    }

    private boolean evaluateFillBlank(String userAnswer, String correctAnswer) {
        String normalizedUser = userAnswer.replaceAll("[\\p{P}\\s]", "").trim();
        String normalizedCorrect = correctAnswer.replaceAll("[\\p{P}\\s]", "").trim();
        return normalizedUser.equals(normalizedCorrect);
    }

    private boolean evaluateRecite(String userAnswer, String correctAnswer) {
        String normalizedUser = userAnswer.replaceAll("\\s+", "").trim();
        String normalizedCorrect = correctAnswer.replaceAll("\\s+", "").trim();
        return normalizedUser.length() == normalizedCorrect.length()
                && normalizedUser.equals(normalizedCorrect);
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    private boolean evaluateAppreciation(String userAnswer, String correctAnswer) {
        List<String> keywords = objectMapper.readValue(correctAnswer, List.class);
        if (keywords == null || keywords.isEmpty()) {
            return false;
        }
        String lower = userAnswer.toLowerCase();
        long matched = keywords.stream().filter(lower::contains).count();
        return matched >= Math.ceil(keywords.size() * 0.6);
    }

    private boolean evaluateCreation(String userAnswer, String theme) {
        var result = aiReviewService.review(theme, userAnswer);
        return result != null && result.getTotal() != null && result.getTotal() >= 60;
    }

    private void recordWrongAnswers(Long userId, List<QuestionBank> questions, Map<Long, String> answers) {
        for (QuestionBank q : questions) {
            if (!isCorrectAnswer(q, answers)) {
                try {
                    wrongBookService.addWrongBook(
                            userId,
                            q.getId(),
                            q.getContent(),
                            q.getAnswer(),
                            answers != null ? answers.get(q.getId()) : null
                    );
                } catch (Exception e) {
                    log.error("错题记录失败: userId={}, questionId={}", userId, q.getId(), e);
                }
            }
        }
    }

    private int calculateProgress(int currentLevel, int maxLevel) {
        if (maxLevel <= 0) {
            return 0;
        }
        int progress = currentLevel * 100 / maxLevel;
        return Math.min(progress, 100);
    }

    @Override
    public PageResult<LevelExam> getExamList(Long userId, int page, int size) {
        Page<LevelExam> p = new Page<>(page, size);
        LambdaQueryWrapper<LevelExam> wrapper = new LambdaQueryWrapper<LevelExam>()
                .eq(LevelExam::getUserId, userId)
                .eq(LevelExam::getDeleted, 0)
                .orderByDesc(LevelExam::getCreatedAt);
        Page<LevelExam> result = levelExamMapper.selectPage(p, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public List<ExamQuestionResponse> getExamQuestions(Long userId, Long examId) {
        LevelExam exam = levelExamMapper.selectById(examId);
        if (exam == null || !exam.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看该考试");
        }

        List<QuestionBank> questions = redisCacheHelper.getList(
                EXAM_QUESTIONS_KEY.formatted(examId), QuestionBank.class);
        if (questions == null || questions.isEmpty()) {
            questions = questionBankMapper.selectList(
                    new LambdaQueryWrapper<QuestionBank>()
                            .eq(QuestionBank::getLevel, exam.getLevel())
                            .eq(QuestionBank::getLevelType, exam.getLevelType())
                            .eq(QuestionBank::getDeleted, 0)
                            .last("LIMIT " + QUESTIONS_PER_EXAM));
        }
        return questions.stream().map(this::convertQuestion).toList();
    }

    @Override
    public ExamResultResponse getExamResult(Long userId, Long examId) {
        LevelExam exam = levelExamMapper.selectById(examId);
        if (exam == null || !exam.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看该考试");
        }
        ExamResultResponse response = new ExamResultResponse();
        response.setExamId(examId);
        response.setLevel(exam.getLevel());
        response.setLevelType(exam.getLevelType());
        response.setTotalScore(exam.getTotalScore() != null ? exam.getTotalScore() : 0);
        response.setMaxScore(QUESTIONS_PER_EXAM * POINTS_PER_QUESTION);
        response.setPassed("PASSED".equals(exam.getStatus()));
        response.setFinishedAt(exam.getFinishedAt());
        return response;
    }

    @Override
    public void cancelExam(Long userId, Long examId) {
        LevelExam exam = levelExamMapper.selectById(examId);
        if (exam == null || !exam.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该考试");
        }
        if (!"ONGOING".equals(exam.getStatus())) {
            throw new BusinessException("考试已结束，无需取消");
        }
        exam.setStatus("CANCELLED");
        exam.setFinishedAt(LocalDateTime.now());
        levelExamMapper.updateById(exam);
        redisCacheHelper.delete(EXAM_QUESTIONS_KEY.formatted(examId));
        redisCacheHelper.delete(EXAM_USER_KEY.formatted(examId));
    }

    @Override
    public List<Map<String, Object>> getModules() {
        return List.of(
                Map.of("moduleId", "professional", "name", "诗词考级（专业版）",
                        "description", "古典诗词鉴赏与创作能力考级，适合诗词爱好者",
                        "maxLevel", MAX_LEVEL_PROFESSIONAL, "enabled", true),
                Map.of("moduleId", "international", "name", "诗词考级（留学生版）",
                        "description", "面向国际中文学习者，侧重理解与翻译能力",
                        "maxLevel", MAX_LEVEL_INTERNATIONAL, "enabled", true)
        );
    }

    @Override
    public List<LevelTextbookResponse> getTextbooks(Long userId) {
        List<LevelTextbook> textbooks = levelTextbookMapper.selectList(
                new LambdaQueryWrapper<LevelTextbook>()
                        .eq(LevelTextbook::getDeleted, 0)
                        .eq(LevelTextbook::getEnabled, 1)
                        .orderByAsc(LevelTextbook::getSortOrder));
        return textbooks.stream().map(t -> {
            LevelTextbookResponse r = new LevelTextbookResponse();
            r.setId(t.getId());
            r.setTextbookCode(t.getTextbookCode());
            r.setModuleId(t.getModuleId());
            r.setName(t.getName());
            r.setStatus(t.getStatus());
            r.setDescription(t.getDescription());
            r.setStartLevel(t.getStartLevel());
            r.setTotalLevels(t.getTotalLevels());
            r.setQuestionCount(t.getQuestionCount());
            r.setSortOrder(t.getSortOrder());
            r.setEnabled(t.getEnabled());
            return r;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getProgress(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        String activeType = user.getLevelType() != null ? user.getLevelType() : "professional";
        int currentLevel = getCurrentLevelByType(user, activeType);
        int maxLevel = "international".equals(activeType) ? MAX_LEVEL_INTERNATIONAL : MAX_LEVEL_PROFESSIONAL;

        long totalExams = levelExamMapper.selectCount(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .ne(LevelExam::getStatus, "ONGOING")
                        .eq(LevelExam::getDeleted, 0));
        long passedExams = levelExamMapper.selectCount(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .eq(LevelExam::getStatus, "PASSED")
                        .eq(LevelExam::getDeleted, 0));

        long totalQuestions = levelExamMapper.selectList(
                new LambdaQueryWrapper<LevelExam>()
                        .eq(LevelExam::getUserId, userId)
                        .eq(LevelExam::getDeleted, 0))
                .stream().mapToLong(e -> QUESTIONS_PER_EXAM).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("currentLevel", currentLevel);
        result.put("levelType", activeType);
        result.put("maxLevel", maxLevel);
        result.put("progress", calculateProgress(currentLevel, maxLevel));
        result.put("totalExams", (int) totalExams);
        result.put("passedExams", (int) passedExams);
        result.put("totalQuestions", (int) totalQuestions);
        return result;
    }
}
