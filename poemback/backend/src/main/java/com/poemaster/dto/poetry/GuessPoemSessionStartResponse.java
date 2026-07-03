package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class GuessPoemSessionStartResponse {

    private String sessionId;
    private List<GuessPoemQuestionResponse> questions;
    private Integer total;
}
