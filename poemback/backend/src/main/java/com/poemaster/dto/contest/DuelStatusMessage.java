package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 对抗赛状态更新 WebSocket 消息。
 * 广播给订阅了 /topic/contest/{contestId}/duel/{duelId} 的客户端。
 */
@Data
public class DuelStatusMessage {

    private Long duelId;
    private Long contestId;
    private String status;
    private Integer currentRound;
    private String currentKeyword;
    private Integer playerAScore;
    private Integer playerBScore;
    private Long roundWinnerId;
    private Long duelWinnerId;
    private LocalDateTime timestamp;
}
