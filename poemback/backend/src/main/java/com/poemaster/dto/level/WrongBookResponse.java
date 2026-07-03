package com.poemaster.dto.level;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WrongBookResponse {

    private Long id;
    private Long userId;
    private Long questionId;
    private String questionType;
    private String questionContent;
    private String userAnswer;
    private String correctAnswer;
    private String explanation;
    private LocalDateTime createdAt;
}
