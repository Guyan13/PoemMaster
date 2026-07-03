package com.poemaster.dto.poetry;

import lombok.Data;
import java.util.List;

@Data
public class RoomResponse {

    private Long roomId;
    /** 匹配ID（兼容前端，同 roomId） */
    private String matchId;
    private String keyword;
    /** 请求的关键词（兼容前端，同 keyword） */
    private String requestedKeyword;
    private String mode;
    private String status;
    /** 阶段：waiting / battle / result */
    private String phase;
    private Integer maxPlayers;
    /** 匹配进度（0-100），创建房间后默认为100 */
    private Integer progress;
    /** 对战已进行秒数 */
    private Integer elapsedSeconds;
    /** 是否扩展过关键词 */
    private Boolean expanded;
    private List<RoomPlayerResponse> players;
    private Long currentUserId;
    private List<RoomMessageResponse> messages;
    private RoomBattleResultResponse result;
}
