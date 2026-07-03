package com.poemaster.service.map;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.CityHeatRankingResponse;
import com.poemaster.dto.map.CityResponse;
import com.poemaster.dto.map.RankingResponse;
import com.poemaster.dto.map.TeamOccupationRankingResponse;
import com.poemaster.dto.map.UnlockRequest;

import java.util.List;

public interface MapService {

    List<CityResponse> listCities(Long userId);

    CityResponse getCityDetail(Long userId, Long cityId);

    void unlockCity(Long userId, Long cityId, UnlockRequest request);

    PageResult<RankingResponse> getPersonalRanking(int page, int size);

    PageResult<CityHeatRankingResponse> getCityHeatRanking(int page, int size);

    PageResult<TeamOccupationRankingResponse> getTeamOccupationRanking(int page, int size);
}
