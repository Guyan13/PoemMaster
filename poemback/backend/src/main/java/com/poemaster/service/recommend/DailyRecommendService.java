package com.poemaster.service.recommend;

import com.poemaster.dto.recommend.DailyRecommendResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日推荐服务。
 */
public interface DailyRecommendService {

    /**
     * 查询指定日期的推荐列表。
     */
    List<DailyRecommendResponse> getDailyRecommends(LocalDate date);
}
