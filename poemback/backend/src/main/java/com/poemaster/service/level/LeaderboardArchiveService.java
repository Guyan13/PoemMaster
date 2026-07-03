package com.poemaster.service.level;

import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.poemaster.dto.level.LeaderboardHistoryResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * 排行榜归档服务。
 */
public interface LeaderboardArchiveService {

    /**
     * 归档当前排行榜快照。
     *
     * @param boardType  榜单类型
     * @param periodType 周期类型
     * @param entries    榜单条目
     */
    void archiveLeaderboard(String boardType, String periodType,
                            List<LeaderboardEntryResponse> entries);

    /**
     * 查询历史排行榜。
     *
     * @param boardType  榜单类型
     * @param periodType 周期类型
     * @param periodDate 周期日期
     * @return 历史榜单
     */
    List<LeaderboardHistoryResponse> getHistory(String boardType,
                                                 String periodType,
                                                 LocalDate periodDate);
}
