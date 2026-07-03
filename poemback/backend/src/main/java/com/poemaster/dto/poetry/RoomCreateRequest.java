package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class RoomCreateRequest {

    private String keyword;
    private String mode;
    private Integer maxPlayers;
}
