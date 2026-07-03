package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;

@Data
public class GuessPoemImagesRequest {

    private String questionId;
    private String title;
    private String author;
    private String dynasty;
    private String fullText;
    private String prompt;
    private String style;
    private List<Scene> scenes;

    @Data
    public static class Scene {
        private String id;
        private String title;
        private String subtitle;
        private List<String> tags;
        private String clue;
        private String art;
    }
}
