package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.*;
import com.poemaster.entity.poetry.GuessPoemHistory;
import com.poemaster.entity.poetry.GuessPoemWrongBook;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.poetry.GuessPoemHistoryMapper;
import com.poemaster.mapper.poetry.GuessPoemWrongBookMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.service.poetry.GuessPoemService;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GuessPoemServiceImpl implements GuessPoemService {

    private static final String CACHE_KEY_PREFIX = "guess:question:";
    private static final String ID_SEQ_KEY = "guess:question:id:seq";
    private static final String SESSION_KEY_PREFIX = "poem:game:guess-session:";
    private static final long CACHE_TTL_MINUTES = 30;
    private static final long SESSION_TTL_MINUTES = 30;
    private static final int SESSION_SIZE = 5;
    private static final int MAX_IMAGE_SCENES = 4;
    private static final String IMAGE_NEGATIVE_PROMPT = "文字，汉字，诗名，作者姓名，题字，字幕，水印，签名，"
            + "印章，二维码，现代建筑，现代服装，照片，低清晰度，模糊，畸形手指，额外肢体";

    private final PoetryMapper poetryMapper;
    private final GuessPoemWrongBookMapper wrongBookMapper;
    private final GuessPoemHistoryMapper historyMapper;
    private final RedisCacheHelper redisCacheHelper;
    private final AiProviderClient aiProviderClient;

    @Override
    public GuessPoemQuestionResponse getQuestion() {
        List<Poetry> all = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .eq(Poetry::getDeleted, 0));
        if (all.isEmpty()) {
            throw new BusinessException("题库为空，请先导入诗词数据");
        }

        Poetry target = all.get(new Random().nextInt(all.size()));
        return buildQuestionResponse(target, all);
    }

    @Override
    public Boolean submitAnswer(Long questionId, GuessPoemAnswerRequest request) {
        String poetryIdStr = redisCacheHelper.get(CACHE_KEY_PREFIX + questionId);
        if (poetryIdStr == null) {
            throw new BusinessException("题目已过期或不存在");
        }
        Poetry poetry = poetryMapper.selectById(Long.valueOf(poetryIdStr));
        if (poetry == null) {
            throw new BusinessException("题目数据异常");
        }
        return poetry.getTitle().equals(request.getAnswer());
    }

    @Override
    public List<GuessPoemQuestionResponse> getQuestions() {
        List<Poetry> all = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .eq(Poetry::getDeleted, 0));
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        Collections.shuffle(all);
        List<Poetry> selected = all.subList(0, Math.min(20, all.size()));
        return selected.stream()
                .map(p -> buildQuestionResponse(p, all))
                .collect(Collectors.toList());
    }

    @Override
    public GuessPoemSessionStartResponse startSession(Long userId) {
        List<Poetry> all = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .eq(Poetry::getDeleted, 0));
        if (all.isEmpty()) {
            throw new BusinessException("题库为空，请先导入诗词数据");
        }

        Collections.shuffle(all);
        List<Poetry> selected = all.subList(0, Math.min(SESSION_SIZE, all.size()));
        List<GuessPoemQuestionResponse> questions = new ArrayList<>();
        List<Long> poetryIds = new ArrayList<>();

        for (Poetry target : selected) {
            GuessPoemQuestionResponse q = buildQuestionResponse(target, all);
            questions.add(q);
            poetryIds.add(target.getId());
        }

        String sessionId = UUID.randomUUID().toString();
        redisCacheHelper.setObject(SESSION_KEY_PREFIX + userId + ":" + sessionId,
                Map.of("poetryIds", poetryIds, "startedAt", System.currentTimeMillis()),
                SESSION_TTL_MINUTES, TimeUnit.MINUTES);

        GuessPoemSessionStartResponse response = new GuessPoemSessionStartResponse();
        response.setSessionId(sessionId);
        response.setQuestions(questions);
        response.setTotal(questions.size());
        return response;
    }

    @Override
    public GuessPoemSessionFinishResponse finishSession(Long userId, GuessPoemSessionFinishRequest request) {
        String sessionId = request.getSessionId();
        @SuppressWarnings("unchecked")
        Map<String, Object> session = redisCacheHelper.getObject(
                SESSION_KEY_PREFIX + userId + ":" + sessionId, Map.class);
        if (session == null) {
            throw new BusinessException("会话已过期或不存在");
        }

        @SuppressWarnings("unchecked")
        List<Long> poetryIds = (List<Long>) session.get("poetryIds");
        Long startedAt = ((Number) session.get("startedAt")).longValue();

        int correctCount = 0;
        for (int i = 0; i < request.getAnswers().size() && i < poetryIds.size(); i++) {
            GuessPoemSessionFinishRequest.AnswerItem answer = request.getAnswers().get(i);
            Long poetryId = poetryIds.get(i);
            Poetry poetry = poetryMapper.selectById(poetryId);
            if (poetry == null) {
                continue;
            }

            boolean correct = Boolean.TRUE.equals(answer.getCorrect());
            if (correct) {
                correctCount++;
            } else {
                GuessPoemWrongBook wrong = new GuessPoemWrongBook();
                wrong.setUserId(userId);
                wrong.setPoetryId(poetryId);
                wrong.setPoetryTitle(poetry.getTitle());
                wrong.setUserAnswer(answer.getAnswer());
                wrong.setCorrectAnswer(poetry.getTitle());
                wrong.setImageUrl(poetry.getImageUrl());
                wrongBookMapper.insert(wrong);
            }
        }

        int total = poetryIds.size();
        int score = correctCount * 20;
        final int durationSeconds = (int) ((System.currentTimeMillis() - startedAt) / 1000);

        GuessPoemHistory history = new GuessPoemHistory();
        history.setUserId(userId);
        history.setTotalQuestions(total);
        history.setCorrectCount(correctCount);
        history.setScore(score);
        history.setDurationSeconds(durationSeconds);
        historyMapper.insert(history);

        redisCacheHelper.delete(SESSION_KEY_PREFIX + userId + ":" + sessionId);

        GuessPoemSessionFinishResponse response = new GuessPoemSessionFinishResponse();
        response.setTotalQuestions(total);
        response.setCorrectCount(correctCount);
        response.setScore(score);
        response.setEarnedPoints(correctCount * 5);
        return response;
    }

    @Override
    public List<GuessPoemWrongBookResponse> getWrongBook(Long userId) {
        List<GuessPoemWrongBook> list = wrongBookMapper.selectList(
                new LambdaQueryWrapper<GuessPoemWrongBook>()
                        .eq(GuessPoemWrongBook::getUserId, userId)
                        .eq(GuessPoemWrongBook::getDeleted, 0)
                        .orderByDesc(GuessPoemWrongBook::getCreatedAt));
        return list.stream().map(this::convertWrongBook).collect(Collectors.toList());
    }

    @Override
    public PageResult<GuessPoemHistoryResponse> getHistory(Long userId, int page, int size) {
        Page<GuessPoemHistory> pageParam = new Page<>(page, size);
        Page<GuessPoemHistory> result = historyMapper.selectPage(pageParam,
                new LambdaQueryWrapper<GuessPoemHistory>()
                        .eq(GuessPoemHistory::getUserId, userId)
                        .eq(GuessPoemHistory::getDeleted, 0)
                        .orderByDesc(GuessPoemHistory::getCreatedAt));
        List<GuessPoemHistoryResponse> list = result.getRecords().stream()
                .map(this::convertHistory)
                .collect(Collectors.toList());
        return PageResult.of(list, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    @Override
    public GuessPoemImageResponse generateImages(Long userId, GuessPoemImageRequest request) {
        List<GuessPoemImageRequest.Scene> scenes = request.getScenes() == null
                ? Collections.emptyList()
                : request.getScenes().stream().limit(MAX_IMAGE_SCENES).toList();
        if (scenes.isEmpty()) {
            throw new BusinessException("缺少图片场景配置");
        }

        List<GuessPoemImageResponse.ImageItem> images = scenes.parallelStream()
                .map(scene -> generateSceneImage(request, scene))
                .filter(item -> item.getImageUrl() != null && !item.getImageUrl().isBlank())
                .toList();
        if (images.isEmpty()) {
            throw new BusinessException(503, "AI 图片生成失败，请检查文生图模型配置后重试");
        }
        GuessPoemImageResponse response = new GuessPoemImageResponse();
        response.setImages(images);
        response.setImageUrl(images.get(0).getImageUrl());
        response.setPrompt(images.get(0).getPrompt());
        response.setMeta(aiProviderClient.imageMeta(images.size(), scenes.size()));
        return response;
    }

    private GuessPoemImageResponse.ImageItem generateSceneImage(
            GuessPoemImageRequest request, GuessPoemImageRequest.Scene scene) {
        String prompt = buildImagePrompt(request, scene);
        String imageUrl = aiProviderClient.generateImage(prompt, IMAGE_NEGATIVE_PROMPT);
        GuessPoemImageResponse.ImageItem item = new GuessPoemImageResponse.ImageItem();
        item.setId(scene.getId());
        item.setImageUrl(imageUrl);
        item.setProvider("ai");
        item.setPrompt(prompt);
        return item;
    }

    private String buildImagePrompt(GuessPoemImageRequest request, GuessPoemImageRequest.Scene scene) {
        return String.join("\n", List.of(
                styleLabel(request.getStyle()),
                "用于“看图猜诗”的单幅线索图，画面必须可读、完整、高清。",
                "诗题：" + firstNonBlank(request.getTitle(), "未知"),
                "作者：" + firstNonBlank(request.getAuthor(), "未知"),
                "诗文：" + firstNonBlank(request.getFullText(), request.getPrompt(), ""),
                "当前画面主题：" + firstNonBlank(scene.getTitle(), "诗意场景"),
                "画面说明：" + firstNonBlank(scene.getSubtitle(), ""),
                "必须体现的线索：" + firstNonBlank(scene.getClue(), joinTags(scene.getTags())),
                "不要出现任何文字、汉字、诗名、作者姓名、题字、字幕、水印、印章或二维码。"));
    }

    private String styleLabel(String style) {
        return switch (firstNonBlank(style)) {
            case "cartoon" -> "精致儿童绘本漫画，色彩明快，线索清楚";
            case "ink" -> "水墨国风插画，留白充足，墨色层次丰富";
            case "storyboard" -> "四格分镜漫画质感，镜头叙事清楚，适合猜诗线索";
            default -> "古风工笔插画，温润设色，人物与场景细节清晰";
        };
    }

    private String joinTags(List<String> tags) {
        return tags == null ? "" : String.join("、", tags);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    private GuessPoemQuestionResponse buildQuestionResponse(Poetry target, List<Poetry> all) {
        Set<String> options = new LinkedHashSet<>();
        options.add(target.getTitle());
        Collections.shuffle(all);
        for (Poetry p : all) {
            if (!p.getTitle().equals(target.getTitle())) {
                options.add(p.getTitle());
            }
            if (options.size() >= 4) {
                break;
            }
        }
        List<String> optionList = new ArrayList<>(options);
        Collections.shuffle(optionList);

        Long questionId = redisCacheHelper.increment(ID_SEQ_KEY, 1);
        redisCacheHelper.set(CACHE_KEY_PREFIX + questionId, String.valueOf(target.getId()),
                CACHE_TTL_MINUTES, TimeUnit.MINUTES);

        GuessPoemQuestionResponse response = new GuessPoemQuestionResponse();
        response.setQuestionId(questionId);
        response.setImageUrl(target.getImageUrl());
        response.setHint(target.getTags());
        response.setOptions(optionList);
        response.setTitle(target.getTitle());
        response.setAuthor(target.getAuthor());
        response.setDynasty(target.getDynasty());
        response.setContent(target.getContent());
        response.setFullText(target.getContent());
        response.setTranslation(target.getTranslation());
        response.setDifficulty("normal");
        response.setTheme(target.getTags());
        return response;
    }

    private GuessPoemWrongBookResponse convertWrongBook(GuessPoemWrongBook wrong) {
        GuessPoemWrongBookResponse response = new GuessPoemWrongBookResponse();
        BeanUtils.copyProperties(wrong, response);
        return response;
    }

    private GuessPoemHistoryResponse convertHistory(GuessPoemHistory history) {
        GuessPoemHistoryResponse response = new GuessPoemHistoryResponse();
        BeanUtils.copyProperties(history, response);
        return response;
    }
}
