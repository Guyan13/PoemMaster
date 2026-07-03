package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class RoomMessageResponse {

    private String player;
    private String content;
    private String type;
    private Integer score;
}
