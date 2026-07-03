package com.poemaster.dto.level;

import lombok.Data;
import java.util.List;

@Data
public class ExamStartResponse {

    private Long examId;
    private Integer level;
    private String levelType;
    private List<ExamQuestionResponse> questions;
}
