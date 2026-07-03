package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 总决赛状态更新 WebSocket 消息。
 * 广播给订阅了 /topic/contest/{contestId}/final 的客户端。
 */
@Data
public class FinalStatusMessage {

    private Long finalId;
    private Long contestId;
    private String status;
    private Integer currentRound;
    private Long currentQuestionId;
    private String currentQuestionContent;
    private LocalDateTime timestamp;
}
