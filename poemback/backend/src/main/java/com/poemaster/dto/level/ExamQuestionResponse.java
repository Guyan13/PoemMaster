package com.poemaster.dto.level;

import lombok.Data;
import java.util.List;

@Data
public class ExamQuestionResponse {

    private Long questionId;
    private String questionType;
    private String content;
    private String hint;

    /**
     * 根据题型复用：
     * - choice: 选项列表 ["A.xxx", "B.xxx", ...]
     * - match:  左侧项列表 ["李白", "杜甫"]
     * - pinyin: 待标注汉字 ["床", "前", "明", "月"]
     * - translation: 原文诗句行列表
     */
    private List<String> options;

    /**
     * 根据题型复用：
     * - match:  右侧项列表 ["诗仙", "诗圣"]
     * - pinyin: 候选拼音（含干扰项）
     * - translation: 参考词汇列表
     */
    private List<String> extraOptions;

    private String answer;
}
