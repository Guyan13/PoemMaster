package com.poemaster.dto.contest;

import lombok.Data;
import java.util.List;

@Data
public class ContestQuestionResponse {

    private Long questionId;
    private String questionType;
    private String content;
    private List<String> options;
    private Integer timeLimitSeconds;
}
