package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class GuessPoemImageResponse {

    private String imageUrl;
    private String prompt;
    private List<ImageItem> images;
    private Map<String, Object> meta;

    @Data
    public static class ImageItem {
        private String id;
        private String imageUrl;
        private String provider;
        private String prompt;
    }
}
