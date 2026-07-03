package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiCreationGenerateResponse {

    private String poem;
    private List<String> words;
    private String tip;
    private Map<String, Object> aiMeta;
    private String inspiration;
    private String suggestedTitle;
    private String suggestedOpening;
}
