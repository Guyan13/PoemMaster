package com.poemaster.service.demo;

import com.poemaster.dto.demo.DemoOverviewResponse;
import com.poemaster.dto.poetry.CreationRankingResponse;
import com.poemaster.dto.poetry.FlowerCommandHistoryResponse;
import com.poemaster.dto.poetry.FlowerCommandRankingResponse;

import java.util.List;

/**
 * 演示数据服务。
 */
public interface DemoService {

    /**
     * 获取新用户演示数据总览。
     *
     * @return 演示数据
     */
    DemoOverviewResponse getOverview();

    /**
     * 获取演示飞花令历史记录。
     */
    List<FlowerCommandHistoryResponse> getFlowerHistory();

    /**
     * 获取演示飞花令排行榜。
     */
    List<FlowerCommandRankingResponse> getFlowerRanking();

    /**
     * 获取演示创作排行榜。
     */
    List<CreationRankingResponse> getCreationRankings();
}
