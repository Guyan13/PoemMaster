package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ContestDuelRoundResponse {

    private Long roundId;
    private Integer roundNumber;
    private String keyword;
    private String playerAAnswer;
    private String playerBAnswer;
    private Boolean playerAValid;
    private Boolean playerBValid;
    private Integer playerATimeMs;
    private Integer playerBTimeMs;
    private Long roundWinnerId;
    private LocalDateTime createdAt;
}
