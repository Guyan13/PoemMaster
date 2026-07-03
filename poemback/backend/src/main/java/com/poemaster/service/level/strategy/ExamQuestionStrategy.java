package com.poemaster.service.level.strategy;

import com.poemaster.entity.level.QuestionBank;
import java.util.List;

/**
 * 组卷策略接口。
 */
public interface ExamQuestionStrategy {

    /**
     * 从题库中按规则选取指定数量的题目。
     *
     * @param pool  候选题目池（已按 level + levelType 过滤）
     * @param level 考试等级
     * @param count 需要选取的题目数量
     * @return 选取后的题目列表
     */
    List<QuestionBank> selectQuestions(List<QuestionBank> pool, int level, int count);
}
