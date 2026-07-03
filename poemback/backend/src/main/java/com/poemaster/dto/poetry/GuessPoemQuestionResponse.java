package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class GuessPoemQuestionResponse {

    private Long questionId;
    private String imageUrl;
    private String hint;
    private List<String> options;

    // 扩展字段，供前端直接使用
    private String title;
    private String author;
    private String dynasty;
    private String content;
    private String fullText;
    private String translation;
    private String difficulty;
    private String theme;
}
