package com.poemaster.dto.level;

import lombok.Data;
import java.util.Map;

@Data
public class ExamSubmitRequest {

    private Map<Long, String> answers;
}
