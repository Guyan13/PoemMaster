package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class MatchResponse {

    private String matchId;
    private Long roomId;
    private String keyword;
    private String requestedKeyword;
    private String mode;
    private String status;
    private String phase;
    private Integer progress;
    private Integer elapsedSeconds;
    private Boolean expanded;
    private List<RoomPlayerResponse> players;
    private Long currentUserId;
}
