package com.poemaster.dto.contest;

import lombok.Data;
import java.util.List;

@Data
public class PracticeStartResponse {

    private Long practiceId;
    private List<ContestQuestionResponse> questions;
    private Integer total;
}
