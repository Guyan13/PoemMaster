package com.poemaster.dto.poetry;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GuessPoemWrongBookResponse {

    private Long id;
    private Long poetryId;
    private String poetryTitle;
    private String userAnswer;
    private String correctAnswer;
    private String imageUrl;
    private LocalDateTime createdAt;
}
