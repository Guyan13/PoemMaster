package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class RoomResultResponse {

    private Long roomId;
    private String keyword;
    private String status;
    private List<RoomPlayerResponse> players;
    private Long winnerId;
}
