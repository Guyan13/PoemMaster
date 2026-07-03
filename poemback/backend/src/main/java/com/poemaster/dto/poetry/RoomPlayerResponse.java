package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class RoomPlayerResponse {

    /** 玩家ID（兼容前端命名，同 userId） */
    private Long id;
    private Long userId;
    private String nickname;
    private String avatar;
    private Integer level;
    private String region;
    /** 是否已准备（兼容前端命名，同 isReady） */
    private Boolean ready;
    private Boolean isReady;
    private Integer score;
    private Boolean eliminated;
    private Boolean forfeited;
}
