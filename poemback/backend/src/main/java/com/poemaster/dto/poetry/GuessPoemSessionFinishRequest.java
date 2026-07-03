package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class GuessPoemSessionFinishRequest {

    private String sessionId;
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private String answer;
        private Boolean correct;
    }
}
