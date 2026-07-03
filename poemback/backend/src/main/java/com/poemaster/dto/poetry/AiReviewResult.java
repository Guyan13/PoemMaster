package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * AI 诗词评分结果。
 */
@Data
public class AiReviewResult {

    private Integer total;
    private String overall;
    private List<Item> items;
    private Map<String, Object> aiMeta;

    @Data
    public static class Item {
        private String label;
        private Integer value;
        private String message;
    }
}
