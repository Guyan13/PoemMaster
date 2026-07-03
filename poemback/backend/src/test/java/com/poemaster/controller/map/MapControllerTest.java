package com.poemaster.controller.map;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.CityHeatRankingResponse;
import com.poemaster.dto.map.CityResponse;
import com.poemaster.dto.map.RankingResponse;
import com.poemaster.dto.map.TeamOccupationRankingResponse;
import com.poemaster.dto.map.UnlockRequest;
import com.poemaster.service.map.MapService;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {

    @Mock
    private MapService mapService;

    @InjectMocks
    private MapController mapController;

    @Test
    void listCities_withUser_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            CityResponse city = new CityResponse();
            city.setCityName("长安");
            when(mapService.listCities(1L)).thenReturn(List.of(city));

            Result<List<CityResponse>> result = mapController.listCities();

            assertEquals(200, result.getCode());
            assertEquals(1, result.getData().size());
            assertEquals("长安", result.getData().get(0).getCityName());
        }
    }

    @Test
    void listCities_withoutUser_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserId).thenReturn(null);
            when(mapService.listCities(null)).thenReturn(Collections.emptyList());

            Result<List<CityResponse>> result = mapController.listCities();

            assertEquals(200, result.getCode());
            assertEquals(0, result.getData().size());
        }
    }

    @Test
    void getCity_withUser_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserId).thenReturn(1L);
            CityResponse city = new CityResponse();
            city.setCityName("长安");
            when(mapService.getCityDetail(1L, 1L)).thenReturn(city);

            Result<CityResponse> result = mapController.getCity(1L);

            assertEquals(200, result.getCode());
            assertEquals("长安", result.getData().getCityName());
        }
    }

    @Test
    void unlockCity_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            UnlockRequest request = new UnlockRequest();
            doNothing().when(mapService).unlockCity(1L, 1L, request);

            Result<Void> result = mapController.unlockCity(1L, request);

            assertEquals(200, result.getCode());
            verify(mapService).unlockCity(1L, 1L, request);
        }
    }

    @Test
    void getRankings_returnsSuccess() {
        when(mapService.getPersonalRanking(1, 10)).thenReturn(PageResult.of(Collections.emptyList(), 0L, 1, 10));

        Result<PageResult<RankingResponse>> result = mapController.getRankings(1, 10);

        assertEquals(200, result.getCode());
        assertEquals(0L, result.getData().getTotal());
    }

    @Test
    void getCityHeatRanking_returnsSuccess() {
        CityHeatRankingResponse r = new CityHeatRankingResponse();
        r.setCityName("长安");
        when(mapService.getCityHeatRanking(1, 10)).thenReturn(PageResult.of(List.of(r), 1L, 1, 10));

        Result<PageResult<CityHeatRankingResponse>> result = mapController.getCityHeatRanking(1, 10);

        assertEquals(200, result.getCode());
        assertEquals("长安", result.getData().getList().get(0).getCityName());
    }

    @Test
    void getTeamOccupationRanking_returnsSuccess() {
        TeamOccupationRankingResponse r = new TeamOccupationRankingResponse();
        r.setTeamName("诗词小队");
        when(mapService.getTeamOccupationRanking(1, 10)).thenReturn(PageResult.of(List.of(r), 1L, 1, 10));

        Result<PageResult<TeamOccupationRankingResponse>> result = mapController.getTeamOccupationRanking(1, 10);

        assertEquals(200, result.getCode());
        assertEquals("诗词小队", result.getData().getList().get(0).getTeamName());
    }
}
