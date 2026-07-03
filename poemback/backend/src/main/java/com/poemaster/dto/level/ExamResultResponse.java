package com.poemaster.dto.level;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExamResultResponse {

    private Long examId;
    private Integer level;
    private String levelType;
    private Integer totalScore;
    private Integer maxScore;
    private Boolean passed;
    private LocalDateTime finishedAt;
}
