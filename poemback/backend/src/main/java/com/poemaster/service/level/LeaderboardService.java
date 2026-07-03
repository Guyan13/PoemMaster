package com.poemaster.service.level;

import com.poemaster.dto.level.LeaderboardEntryResponse;

import java.util.List;

/**
 * 过级排行榜服务接口。
 */
public interface LeaderboardService {

    /**
     * 获取过级排行榜。
     *
     * @param levelType 等级类型：professional / international
     * @param limit     取前 N 名（默认 50，最大 100）
     * @return 排行榜列表（已按排名升序排列）
     */
    List<LeaderboardEntryResponse> getLeaderboard(String levelType, int limit);
}
