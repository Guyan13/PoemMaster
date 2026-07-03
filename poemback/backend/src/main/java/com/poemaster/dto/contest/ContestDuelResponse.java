package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ContestDuelResponse {

    private Long duelId;
    private Long contestId;
    private Long playerAId;
    private String playerANickname;
    private Long playerBId;
    private String playerBNickname;
    private Long winnerId;
    private String status;
    private Integer playerAScore;
    private Integer playerBScore;
    private Integer currentRound;
    private Integer totalRounds;
    private String currentKeyword;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private List<ContestDuelRoundResponse> rounds;
}
