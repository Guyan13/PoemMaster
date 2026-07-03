package com.poemaster.dto.poetry;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GuessPoemHistoryResponse {

    private Long id;
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private Integer durationSeconds;
    private LocalDateTime createdAt;
}
