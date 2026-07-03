package com.poemaster.dto.contest;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 诗词大会排名更新消息。
 * 通过 WebSocket STOMP 广播给订阅了 /topic/contest/{contestId}/ranking 的客户端。
 */
@Data
public class RankingUpdateMessage {

    private Long contestId;
    private List<RankingEntry> ranking;
    private LocalDateTime timestamp;
}
