package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FinalRoundResponse {

    private Long roundId;
    private Integer roundNumber;
    private Long questionId;
    private String questionContent;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}
