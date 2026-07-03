package com.poemaster.service.level.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.poemaster.dto.admin.SeedResult;
import com.poemaster.entity.level.QuestionBank;
import com.poemaster.mapper.level.QuestionBankMapper;
import com.poemaster.service.poetry.support.AiProviderClient;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionBankSeeder {

    private static final int BATCH_SIZE = 5;
    private static final double TEMPERATURE = 0.7;
    private static final int MAX_TOKENS = 3000;
    private static final int API_DELAY_MS = 1500;

    private static final String SYSTEM_PROMPT = "你是中国古典诗词题库专家。你需要生成诗词过级考试题目，严格遵守JSON格式。\n"
            + "难度等级说明：\n"
            + "L1-L3：基础诗人（李白、杜甫、王维、孟浩然等），名句为主\n"
            + "L4-L7：中阶诗人（李商隐、杜牧、柳宗元、韩愈等），需要理解意境\n"
            + "L8-L10：高阶诗词（诗经、楚辞、乐府诗），需要深度赏析\n"
            + "国际版题目需中英双语，用简单英文辅助理解。";

    private static final Map<String, Map<String, int[]>> RATIO_MAP = Map.of(
            "professional", Map.of(
                    "L1-L3", new int[]{4, 4, 2, 0},
                    "L4-L7", new int[]{5, 5, 6, 4},
                    "L8-L10", new int[]{4, 4, 6, 6}),
            "international", Map.of(
                    "L1-L3", new int[]{5, 3, 2, 0},
                    "L4-L7", new int[]{6, 5, 5, 4},
                    "L8-L10", new int[]{5, 5, 5, 5}));

    private static final String[][] PROFESSIONAL_TYPES = {
            {"fill_blank", "填空题"}, {"recite", "默写题"}, {"appreciation", "赏析题"}, {"creation", "创作题"}};
    private static final String[][] INTERNATIONAL_TYPES = {
            {"choice", "选择题"}, {"match", "连线题"}, {"pinyin", "拼音题"}, {"translation", "翻译题"}};

    private final AiProviderClient aiProviderClient;
    private final QuestionBankMapper questionBankMapper;

    private final Object lock = new Object();
    private final ExecutorService seedExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "question-seeder");
        t.setDaemon(true);
        return t;
    });

    @PreDestroy
    public void shutdown() {
        seedExecutor.shutdownNow();
    }

    public void seedAsync(String levelType, Integer level, int countPerLevel) {
        seedExecutor.submit(() -> {
            try {
                if (level != null) {
                    seedLevel(levelType, level, countPerLevel);
                } else {
                    seedLevelType(levelType, countPerLevel);
                }
                log.info("Question seed completed for {}/level={}", levelType, level);
            } catch (Exception e) {
                log.error("Question seed failed for {}/level={}", levelType, level, e);
            }
        });
    }

    public SeedResult seedLevelType(String levelType, int countPerLevel) {
        SeedResult result = new SeedResult();
        String[][] types = "professional".equals(levelType) ? PROFESSIONAL_TYPES : INTERNATIONAL_TYPES;

        for (int level = 1; level <= 10; level++) {
            int[] ratios = getRatios(levelType, level);
            for (int t = 0; t < types.length; t++) {
                int target = ratios[t];
                if (target <= 0) continue;
                int targetCount = countPerLevel * target / sum(ratios);
                if (targetCount < 1) targetCount = 1;
                try {
                    int existing = countExisting(levelType, level, types[t][0]);
                    int need = targetCount - existing;
                    if (need <= 0) {
                        result.addDetail(SeedResult.LevelTypeResult.success(levelType, level, types[t][0], 0, existing));
                        continue;
                    }
                    int generated = generateAndInsert(levelType, level, types[t][0], types[t][1], need);
                    result.addDetail(SeedResult.LevelTypeResult.success(levelType, level, types[t][0], generated, existing));
                } catch (Exception e) {
                    log.error("Failed to seed {}/L{}/{}", levelType, level, types[t][0], e);
                    result.addDetail(SeedResult.LevelTypeResult.failure(levelType, level, types[t][0], e.getMessage()));
                }
            }
        }
        return result;
    }

    public SeedResult seedLevel(String levelType, int level, int countPerLevel) {
        SeedResult result = new SeedResult();
        String[][] types = "professional".equals(levelType) ? PROFESSIONAL_TYPES : INTERNATIONAL_TYPES;
        int[] ratios = getRatios(levelType, level);

        for (int t = 0; t < types.length; t++) {
            int target = ratios[t];
            if (target <= 0) continue;
            int targetCount = countPerLevel * target / sum(ratios);
            if (targetCount < 1) targetCount = 1;
            try {
                int existing = countExisting(levelType, level, types[t][0]);
                int need = targetCount - existing;
                if (need <= 0) {
                    result.addDetail(SeedResult.LevelTypeResult.success(levelType, level, types[t][0], 0, existing));
                    continue;
                }
                int generated = generateAndInsert(levelType, level, types[t][0], types[t][1], need);
                result.addDetail(SeedResult.LevelTypeResult.success(levelType, level, types[t][0], generated, existing));
            } catch (Exception e) {
                log.error("Failed to seed {}/L{}/{}", levelType, level, types[t][0], e);
                result.addDetail(SeedResult.LevelTypeResult.failure(levelType, level, types[t][0], e.getMessage()));
            }
        }
        return result;
    }

    public SeedResult.SeedStatusResponse getStatus() {
        SeedResult.SeedStatusResponse resp = new SeedResult.SeedStatusResponse();
        for (int level = 1; level <= 10; level++) {
            for (String[] type : PROFESSIONAL_TYPES) {
                long cnt = countExisting("professional", level, type[0]);
                resp.getProfessional().add(SeedResult.SeedStatusItem.of(level, type[0], cnt));
            }
            for (String[] type : INTERNATIONAL_TYPES) {
                long cnt = countExisting("international", level, type[0]);
                resp.getInternational().add(SeedResult.SeedStatusItem.of(level, type[0], cnt));
            }
        }
        return resp;
    }

    private int generateAndInsert(String levelType, int level, String questionType, String typeName, int need) {
        int generated = 0;
        int batches = (need + BATCH_SIZE - 1) / BATCH_SIZE;

        for (int b = 0; b < batches; b++) {
            int batchCount = Math.min(BATCH_SIZE, need - generated);
            String prompt = buildPrompt(levelType, level, questionType, typeName, batchCount);
            try {
                JsonNode data;
                synchronized (lock) {
                    data = aiProviderClient.completeJson(SYSTEM_PROMPT, prompt, TEMPERATURE, MAX_TOKENS);
                    Thread.sleep(API_DELAY_MS);
                }
                JsonNode questions = findQuestionsArray(data);
                if (questions != null) {
                    for (JsonNode q : questions) {
                        try {
                            QuestionBank entity = parseQuestion(q, levelType, level, questionType);
                            if (entity != null && insertIfNotDuplicate(entity)) {
                                generated++;
                            }
                        } catch (Exception e) {
                            log.warn("Failed to parse/insert question: {}", e.getMessage());
                        }
                    }
                } else {
                    log.warn("No questions array found in AI response for {}/L{}/{}: {}",
                            levelType, level, questionType,
                            data.toString().substring(0, Math.min(200, data.toString().length())));
                }
            } catch (Exception e) {
                log.warn("AI call failed for {}/L{}/{} batch {}: {}", levelType, level, questionType, b, e.getMessage());
            }
        }
        return generated;
    }

    private JsonNode findQuestionsArray(JsonNode data) {
        if (data.isArray()) return data;
        JsonNode q = data.path("questions");
        if (q.isArray() && q.size() > 0) return q;
        for (String key : new String[]{"items", "list", "data", "results"}) {
            JsonNode node = data.path(key);
            if (node.isArray() && node.size() > 0) return node;
        }
        for (JsonNode child : data) {
            if (child.isArray() && child.size() > 0) return child;
        }
        return null;
    }

    private QuestionBank parseQuestion(JsonNode q, String levelType, int level, String questionType) {
        String content = q.path("content").asText();
        if (content.isBlank()) {
            content = q.path("title").asText("");
        }
        if (content.isBlank()) {
            content = q.path("question").asText("");
        }
        if (content.isBlank()) {
            log.debug("Skipping question with no content field: type={}", questionType);
            return null;
        }

        QuestionBank entity = new QuestionBank();
        entity.setLevel(level);
        entity.setLevelType(levelType);
        entity.setQuestionType(questionType);
        entity.setContent(content);
        entity.setScore(10);

        String category = q.path("category").asText("");
        entity.setCategory(category.isBlank() ? "古典诗词" : category);

        JsonNode options = q.path("options");
        if (!options.isMissingNode() && !options.isNull()) {
            entity.setOptions(options.toString());
        }

        JsonNode answer = q.path("answer");
        if (answer.isTextual()) {
            entity.setAnswer(answer.asText());
        } else if (!answer.isMissingNode()) {
            entity.setAnswer(answer.toString());
        } else {
            entity.setAnswer("");
        }

        return entity;
    }

    private boolean insertIfNotDuplicate(QuestionBank entity) {
        long existing = questionBankMapper.selectCount(
                new LambdaQueryWrapper<QuestionBank>()
                        .eq(QuestionBank::getLevel, entity.getLevel())
                        .eq(QuestionBank::getLevelType, entity.getLevelType())
                        .eq(QuestionBank::getQuestionType, entity.getQuestionType())
                        .eq(QuestionBank::getContent, entity.getContent())
                        .eq(QuestionBank::getDeleted, 0));
        if (existing > 0) return false;
        questionBankMapper.insert(entity);
        return true;
    }

    private int countExisting(String levelType, int level, String questionType) {
        return questionBankMapper.selectCount(
                new LambdaQueryWrapper<QuestionBank>()
                        .eq(QuestionBank::getLevel, level)
                        .eq(QuestionBank::getLevelType, levelType)
                        .eq(QuestionBank::getQuestionType, questionType)
                        .eq(QuestionBank::getDeleted, 0)).intValue();
    }

    private int[] getRatios(String levelType, int level) {
        Map<String, int[]> map = RATIO_MAP.get(levelType);
        if (map == null) return new int[]{0, 0, 0, 0};
        if (level <= 3) return map.get("L1-L3");
        if (level <= 7) return map.get("L4-L7");
        return map.get("L8-L10");
    }

    private int sum(int[] arr) {
        int s = 0;
        for (int v : arr) s += v;
        return s;
    }

    private String buildPrompt(String levelType, int level, String questionType, String typeName, int count) {
        String langHint = "international".equals(levelType)
                ? "\n题目需要中英双语格式，英文辅助中文初级学习者理解。"
                : "\n题目内容全部使用中文，面向以中文为母语的诗词爱好者。";

        String levelHint = switch (level) {
            case 1, 2, 3 -> "基础等级，选取李白、杜甫、王维、孟浩然等诗人的家喻户晓名句。";
            case 4, 5, 6, 7 -> "中等等级，选取李商隐、杜牧、柳宗元、韩愈、苏轼等的经典作品。";
            default -> "高等级，选取诗经、楚辞、乐府诗、长篇古诗等深度内容。";
        };

        String outputFormat = "输出JSON格式：{\"questions\":[{%s}]}";

        return switch (questionType) {
            case "fill_blank" -> String.format(
                    "为%s版 L%d 生成%d道%s。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"请填写诗句中的空缺。诗句：{诗句}，作者：{作者}，出处：{诗名}\","
                                    + "\"options\":[\"A.{词}\",\"B.{词}\",\"C.{词}\",\"D.{词}\"],"
                                    + "\"answer\":\"A\",\"category\":\"唐诗\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "recite" -> String.format(
                    "为%s版 L%d 生成%d道%s。给出诗句上半句或下半句，要求默写出另一半。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"请默写诗句的下半句：'{半句诗}'（{作者}《{诗名}》）\","
                                    + "\"answer\":\"正确答案\",\"category\":\"唐诗\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "appreciation" -> String.format(
                    "为%s版 L%d 生成%d道%s。给出诗句问修辞手法、意境或情感表达。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"赏析诗句：'{诗句}'（{作者}《{诗名}》）。问题：{具体赏析问题}\","
                                    + "\"options\":[\"A.{选项}\",\"B.{选项}\",\"C.{选项}\",\"D.{选项}\"],"
                                    + "\"answer\":\"A\",\"category\":\"唐诗\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "creation" -> String.format(
                    "为%s版 L%d 生成%d道%s。给出创作主题+格式要求+评分要点。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"主题：{主题}。格式要求：{格式}。评分要点：{要点}\","
                                    + "\"answer\":\"{评分标准}\",\"category\":\"创作\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "choice" -> String.format(
                    "为%s版 L%d 生成%d道%s。中英双语，测试对诗词基本内容的理解。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"{英文}\\n{中文}\","
                                    + "\"options\":[\"A.{英文选项}\",\"B.{英文选项}\",\"C.{英文选项}\",\"D.{英文选项}\"],"
                                    + "\"answer\":\"A\",\"category\":\"唐诗\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "match" -> String.format(
                    "为%s版 L%d 生成%d道%s。左边中文诗人/诗句，右边英文释义。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"将下列诗人/诗句与英文释义连线\","
                                    + "\"options\":{\"left\":[\"李白\",\"杜甫\"],\"right\":[\"Li Bai\",\"Du Fu\"]},"
                                    + "\"answer\":\"{\\\"李白\\\":\\\"Li Bai\\\",\\\"杜甫\\\":\\\"Du Fu\\\"}\",\"category\":\"诗人\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "pinyin" -> String.format(
                    "为%s版 L%d 生成%d道%s。给汉字从候选拼音中选正确拼音。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"为以下汉字选择正确拼音\","
                                    + "\"options\":{\"characters\":[\"床\",\"前\"],\"candidates\":[\"chuang\",\"qian\",\"chuang\",\"qian\"]},"
                                    + "\"answer\":\"{\\\"床\\\":\\\"chuang\\\",\\\"前\\\":\\\"qian\\\"}\",\"category\":\"拼音\""),
                    levelType, level, count, typeName, levelHint, langHint);
            case "translation" -> String.format(
                    "为%s版 L%d 生成%d道%s。给出中文诗句要求翻译为英文。%s%s\n\n"
                            + String.format(outputFormat,
                            "\"content\":\"将以下诗句翻译为英文：'{诗句}'（{作者}）\","
                                    + "\"answer\":\"参考译文：{英文}|关键词：[k1,k2]\",\"category\":\"翻译\""),
                    levelType, level, count, typeName, levelHint, langHint);
            default -> "";
        };
    }
}
