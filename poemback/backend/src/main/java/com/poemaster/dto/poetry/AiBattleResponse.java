package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiBattleResponse {

    private String battleId;
    private String roomId;
    private String keyword;
    private String status;
    private String phase;
    private Integer currentRound;
    private Integer totalRounds;
    private Integer playerScore;
    private Integer aiScore;
    private List<Player> players;
    private List<Message> messages;
    private Map<String, Object> result;
    private List<RoundRecord> rounds;

    @Data
    public static class RoundRecord {
        private Integer round;
        private String playerAnswer;
        private String aiAnswer;
        private Boolean playerValid;
        private Boolean aiValid;
    }

    @Data
    public static class Player {
        private String id;
        private String avatar;
        private String nickname;
        private Integer level;
        private String region;
        private Boolean ready;
        private Integer score;
        private Boolean eliminated;
    }

    @Data
    public static class Message {
        private String player;
        private String type;
        private String content;
        private Integer score;
        private Boolean duplicate;
        private Map<String, Object> aiMeta;
        private Long createdAt;
    }
}
