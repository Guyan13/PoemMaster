package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;

@Data
public class AiBattleActionResponse {

    private String battleId;
    private String roomId;
    private String keyword;
    private String status;
    private String phase;
    private Integer currentRound;
    private Integer totalRounds;
    private Integer playerScore;
    private Integer aiScore;
    private List<AiBattleResponse.RoundRecord> rounds;
    private List<AiBattleResponse.Player> players;
    private List<AiBattleResponse.Message> messages;

    private AiBattleResponse room;
    private BattleScoreResult submitResult;
    private BattleScoreResult aiResult;

    @Data
    public static class BattleScoreResult {
        private Boolean isValid;
        private Integer score;
        private Boolean duplicate;
        private String content;
    }
}
