package com.poemaster.scheduler;

import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.service.level.LeaderboardArchiveService;
import com.poemaster.service.level.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 排行榜定时刷新定时器。
 *
 * <p>每小时刷新日榜，每日 0 点刷新周榜与赛季榜。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankingScheduler {

    private final LeaderboardService leaderboardService;
    private final LeaderboardArchiveService archiveService;

    private static final int ARCHIVE_TOP_N = 100;

    /**
     * 每小时刷新日榜（整点执行）。
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void archiveDailyLeaderboard() {
        log.info("开始归档日榜...");
        archive("level", "professional", "daily");
        archive("level", "international", "daily");
    }

    /**
     * 每日 0 点刷新周榜。
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void archiveWeeklyLeaderboard() {
        log.info("开始归档周榜...");
        archive("level", "professional", "weekly");
        archive("level", "international", "weekly");
    }

    /**
     * 每日 0 点刷新赛季榜。
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void archiveSeasonLeaderboard() {
        log.info("开始归档赛季榜...");
        archive("level", "professional", "season");
        archive("level", "international", "season");
    }

    private void archive(String boardType, String levelType, String periodType) {
        try {
            List<LeaderboardEntryResponse> entries = leaderboardService
                    .getLeaderboard(levelType, ARCHIVE_TOP_N);
            if (entries == null || entries.isEmpty()) {
                return;
            }
            archiveService.archiveLeaderboard(boardType + ":" + levelType, periodType, entries);
            log.info("排行榜归档完成: boardType={}, levelType={}, periodType={}, entries={}",
                    boardType, levelType, periodType, entries.size());
        } catch (Exception e) {
            log.error("排行榜归档失败: boardType={}, levelType={}, periodType={}",
                    boardType, levelType, periodType, e);
        }
    }
}
