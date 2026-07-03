package com.poemaster.dto.poetry;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AiBattleStateResponse {

    private String battleId;
    private String roomId;
    private String keyword;
    private String difficulty;
    private String phase;
    private List<Player> players;
    private List<Message> messages;
    private Map<String, Object> result;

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
