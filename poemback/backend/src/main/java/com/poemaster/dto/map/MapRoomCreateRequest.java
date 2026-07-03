package com.poemaster.dto.map;

import lombok.Data;

@Data
public class MapRoomCreateRequest {

    private Long cityId;
    private Long teamId;
    private String mode;
    private String matchType;
}
