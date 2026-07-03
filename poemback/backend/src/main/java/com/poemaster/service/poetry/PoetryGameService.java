package com.poemaster.service.poetry;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.FlowerCommandHistoryResponse;
import com.poemaster.dto.poetry.FlowerCommandRankingResponse;
import com.poemaster.dto.poetry.FlowerCommandResponse;
import com.poemaster.dto.poetry.FlowerCommandSubmitRequest;

import java.util.List;

/**
 * 诗词游戏服务接口。
 */
public interface PoetryGameService {

    String getRandomKeyword();

    FlowerCommandResponse submitFlowerCommand(Long userId, FlowerCommandSubmitRequest request);

    PageResult<FlowerCommandHistoryResponse> getHistory(Long userId, int page, int size);

    List<FlowerCommandRankingResponse> getRanking();
}
