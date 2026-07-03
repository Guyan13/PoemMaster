package com.poemaster.websocket;

import com.poemaster.dto.contest.RankingUpdateMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

/**
 * 诗词大会排名 WebSocket 控制器。
 *
 * <p>前端订阅 /topic/contest/{contestId}/ranking 即可接收实时排名更新。
 * 服务端在每次答题提交后主动推送 {@link RankingUpdateMessage}。
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class ContestRankingController {

    /**
     * 处理客户端显式订阅请求（可选，主要用于日志记录）。
     * 实际排名推送由 {@link com.poemaster.service.contest.impl.ContestServiceImpl} 在答题后触发。
     */
    @SubscribeMapping("/contest/{contestId}/ranking")
    public void subscribeRanking(@DestinationVariable Long contestId) {
        log.debug("客户端订阅排名更新，contestId={}", contestId);
    }
}
