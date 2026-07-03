package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ContestFinalResponse {

    private Long finalId;
    private Long contestId;
    private String status;
    private Integer currentRound;
    private Integer totalRounds;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private List<ParticipantEntry> participants;
    private List<FinalRoundResponse> rounds;

    @Data
    public static class ParticipantEntry {
        private Long userId;
        private String nickname;
        private Integer quizScore;
        private Integer creationScore;
        private Integer totalScore;
        private Integer rank;
    }
}
