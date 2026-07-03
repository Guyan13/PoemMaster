package com.poemaster.service.level.strategy;

import com.poemaster.entity.level.QuestionBank;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 留学生版组卷策略。
 *
 * <p>题型配比（按等级分段）：
 * <ul>
 *   <li>L1-L3：选择 50%、连线 30%、拼音 20%</li>
 *   <li>L4-L7：选择 30%、连线 25%、拼音 25%、翻译 20%</li>
 *   <li>L8-L10：选择 25%、连线 25%、拼音 25%、翻译 25%</li>
 * </ul>
 */
@Component
public class InternationalQuestionStrategy implements ExamQuestionStrategy {

    @Override
    public List<QuestionBank> selectQuestions(List<QuestionBank> pool, int level, int count) {
        Map<String, Integer> ratio = getRatio(level);
        return selectByRatio(pool, ratio, count);
    }

    private Map<String, Integer> getRatio(int level) {
        Map<String, Integer> ratio = new LinkedHashMap<>();
        if (level <= 3) {
            ratio.put("choice", 5);
            ratio.put("match", 3);
            ratio.put("pinyin", 2);
        } else if (level <= 7) {
            ratio.put("choice", 30);
            ratio.put("match", 25);
            ratio.put("pinyin", 25);
            ratio.put("translation", 20);
        } else {
            ratio.put("choice", 25);
            ratio.put("match", 25);
            ratio.put("pinyin", 25);
            ratio.put("translation", 25);
        }
        return ratio;
    }

    private List<QuestionBank> selectByRatio(List<QuestionBank> pool, Map<String, Integer> ratio, int count) {
        Map<String, List<QuestionBank>> grouped = new HashMap<>();
        for (QuestionBank q : pool) {
            grouped.computeIfAbsent(q.getQuestionType(), k -> new ArrayList<>()).add(q);
        }

        int totalWeight = ratio.values().stream().mapToInt(Integer::intValue).sum();
        List<QuestionBank> result = new ArrayList<>();
        Random random = new Random();

        for (Map.Entry<String, Integer> entry : ratio.entrySet()) {
            String type = entry.getKey();
            int weight = entry.getValue();
            int typeCount = Math.max(1, count * weight / totalWeight);

            List<QuestionBank> candidates = grouped.getOrDefault(type, Collections.emptyList());
            if (candidates.isEmpty()) {
                continue;
            }
            Collections.shuffle(candidates, random);
            result.addAll(candidates.subList(0, Math.min(typeCount, candidates.size())));
        }

        // 补足数量
        if (result.size() < count) {
            Set<Long> selectedIds = result.stream().map(QuestionBank::getId).collect(HashSet::new, HashSet::add, HashSet::addAll);
            List<QuestionBank> remaining = pool.stream()
                    .filter(q -> !selectedIds.contains(q.getId()))
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
            Collections.shuffle(remaining, random);
            int need = count - result.size();
            result.addAll(remaining.subList(0, Math.min(need, remaining.size())));
        }

        Collections.shuffle(result, random);
        return result.size() > count ? result.subList(0, count) : result;
    }
}
