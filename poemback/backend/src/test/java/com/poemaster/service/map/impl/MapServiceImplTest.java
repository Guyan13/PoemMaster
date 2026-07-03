package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.poemaster.dto.map.CityHeatRankingResponse;
import com.poemaster.dto.map.CityResponse;
import com.poemaster.dto.map.RankingResponse;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.TeamOccupationRankingResponse;
import com.poemaster.dto.map.UnlockRequest;
import com.poemaster.entity.map.CityOccupation;
import com.poemaster.entity.map.CityPoetry;
import com.poemaster.entity.map.Team;
import com.poemaster.entity.map.TeamMember;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.CityOccupationMapper;
import com.poemaster.mapper.map.CityPoetryMapper;
import com.poemaster.mapper.map.TeamMapper;
import com.poemaster.mapper.map.TeamMemberMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapServiceImplTest {

    @Mock
    private CityPoetryMapper cityPoetryMapper;
    @Mock
    private CityOccupationMapper cityOccupationMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private TeamMemberMapper teamMemberMapper;
    @Mock
    private TeamMapper teamMapper;

    @InjectMocks
    private MapServiceImpl mapService;

    @Test
    void listCities_withoutUser_returnsAllUnlockedFalse() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");
        city.setDeleted(0);
        when(cityPoetryMapper.selectList(any())).thenReturn(List.of(city));

        List<CityResponse> result = mapService.listCities(null);

        assertEquals(1, result.size());
        assertEquals("长安", result.get(0).getCityName());
        assertFalse(result.get(0).getIsUnlocked());
    }

    @Test
    void listCities_withUser_returnsUnlockedTrueForOccupied() {
        CityPoetry city1 = new CityPoetry();
        city1.setId(1L);
        city1.setCityName("长安");
        city1.setDeleted(0);
        CityPoetry city2 = new CityPoetry();
        city2.setId(2L);
        city2.setCityName("洛阳");
        city2.setDeleted(0);
        when(cityPoetryMapper.selectList(any())).thenReturn(List.of(city1, city2));

        CityOccupation occ = new CityOccupation();
        occ.setCityPoetryId(1L);
        when(cityOccupationMapper.selectList(any())).thenReturn(List.of(occ));

        List<CityResponse> result = mapService.listCities(1L);

        assertEquals(2, result.size());
        assertTrue(result.get(0).getIsUnlocked());
        assertFalse(result.get(1).getIsUnlocked());
    }

    @Test
    void getCityDetail_success_withoutUser() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);

        CityResponse result = mapService.getCityDetail(null, 1L);

        assertNotNull(result);
        assertEquals("长安", result.getCityName());
        assertFalse(result.getIsUnlocked());
    }

    @Test
    void getCityDetail_success_withUser_unlocked() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);
        when(cityOccupationMapper.selectCount(any())).thenReturn(1L);

        CityResponse result = mapService.getCityDetail(1L, 1L);

        assertNotNull(result);
        assertTrue(result.getIsUnlocked());
    }

    @Test
    void getCityDetail_notFound_throws() {
        when(cityPoetryMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> mapService.getCityDetail(null, 1L));
    }

    @Test
    void unlockCity_success_withoutTeam() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setLatitude(new BigDecimal("34.26"));
        city.setLongitude(new BigDecimal("108.95"));
        city.setUnlockRadiusMeters(5000);
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);
        when(cityOccupationMapper.selectCount(any())).thenReturn(0L);
        when(teamMemberMapper.selectOne(any())).thenReturn(null);

        UnlockRequest request = new UnlockRequest();
        request.setLatitude(new BigDecimal("34.26"));
        request.setLongitude(new BigDecimal("108.95"));

        assertDoesNotThrow(() -> mapService.unlockCity(1L, 1L, request));

        verify(cityOccupationMapper).insert(argThat(o -> o.getTeamId() == null && o.getPointsEarned() == 10));
        verify(teamMapper, never()).updateById(any());
    }

    @Test
    void unlockCity_success_withTeam_addsTeamPoints() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setLatitude(new BigDecimal("34.26"));
        city.setLongitude(new BigDecimal("108.95"));
        city.setUnlockRadiusMeters(5000);
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);
        when(cityOccupationMapper.selectCount(any())).thenReturn(0L);

        TeamMember member = new TeamMember();
        member.setTeamId(10L);
        when(teamMemberMapper.selectOne(any())).thenReturn(member);

        Team team = new Team();
        team.setId(10L);
        team.setTotalPoints(50);
        team.setDeleted(0);
        when(teamMapper.selectById(10L)).thenReturn(team);

        UnlockRequest request = new UnlockRequest();
        request.setLatitude(new BigDecimal("34.26"));
        request.setLongitude(new BigDecimal("108.95"));

        assertDoesNotThrow(() -> mapService.unlockCity(1L, 1L, request));

        verify(cityOccupationMapper).insert(argThat(o -> o.getTeamId() != null && o.getTeamId().equals(10L)));
        verify(teamMapper).updateById(argThat(t -> t.getTotalPoints().equals(60)));
    }

    @Test
    void unlockCity_tooFar_throws() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setLatitude(new BigDecimal("34.26"));
        city.setLongitude(new BigDecimal("108.95"));
        city.setUnlockRadiusMeters(100);
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);

        UnlockRequest request = new UnlockRequest();
        request.setLatitude(new BigDecimal("39.90"));
        request.setLongitude(new BigDecimal("116.40"));

        assertThrows(BusinessException.class, () -> mapService.unlockCity(1L, 1L, request));
    }

    @Test
    void unlockCity_alreadyOccupied_throws() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setLatitude(new BigDecimal("34.26"));
        city.setLongitude(new BigDecimal("108.95"));
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);
        when(cityOccupationMapper.selectCount(any())).thenReturn(1L);

        UnlockRequest request = new UnlockRequest();
        request.setLatitude(new BigDecimal("34.26"));
        request.setLongitude(new BigDecimal("108.95"));

        assertThrows(BusinessException.class, () -> mapService.unlockCity(1L, 1L, request));
    }

    @Test
    void unlockCity_missingCoordinates_throws() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setLatitude(null);
        city.setLongitude(null);
        city.setDeleted(0);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);

        UnlockRequest request = new UnlockRequest();
        request.setLatitude(new BigDecimal("34.26"));
        request.setLongitude(new BigDecimal("108.95"));

        assertThrows(BusinessException.class, () -> mapService.unlockCity(1L, 1L, request));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getPersonalRanking_success() {
        Map<String, Object> row1 = Map.of(
                "userId", 1L,
                "occupiedCount", 5L,
                "totalPoints", 50L
        );
        Map<String, Object> row2 = Map.of(
                "userId", 2L,
                "occupiedCount", 3L,
                "totalPoints", 30L
        );
        when(cityOccupationMapper.selectRankingPage(0, 10)).thenReturn(List.of(row1, row2));
        when(cityOccupationMapper.selectRankingTotal()).thenReturn(2L);

        User user1 = new User();
        user1.setId(1L);
        user1.setNickname("用户1");
        User user2 = new User();
        user2.setId(2L);
        user2.setNickname("用户2");
        when(userMapper.selectBatchIds(List.of(1L, 2L))).thenReturn(List.of(user1, user2));

        PageResult<RankingResponse> result = mapService.getPersonalRanking(1, 10);

        assertEquals(2, result.getList().size());
        assertEquals(2L, result.getTotal());
        assertEquals("用户1", result.getList().get(0).getNickname());
        assertEquals(5, result.getList().get(0).getOccupiedCount());
        assertEquals(50, result.getList().get(0).getTotalPoints());
    }

    @Test
    void getPersonalRanking_empty() {
        when(cityOccupationMapper.selectRankingPage(0, 10)).thenReturn(Collections.emptyList());
        when(cityOccupationMapper.selectRankingTotal()).thenReturn(0L);

        PageResult<RankingResponse> result = mapService.getPersonalRanking(1, 10);

        assertTrue(result.getList().isEmpty());
        assertEquals(0L, result.getTotal());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getCityHeatRanking_success() {
        Map<String, Object> row1 = Map.of(
                "cityId", 1L,
                "cityName", "长安",
                "occupationCount", 15L
        );
        Map<String, Object> row2 = Map.of(
                "cityId", 2L,
                "cityName", "洛阳",
                "occupationCount", 8L
        );
        when(cityOccupationMapper.selectCityHeatRankingPage(0, 10)).thenReturn(List.of(row1, row2));
        when(cityOccupationMapper.selectCityHeatRankingTotal()).thenReturn(2L);

        PageResult<CityHeatRankingResponse> result = mapService.getCityHeatRanking(1, 10);

        assertEquals(2, result.getList().size());
        assertEquals("长安", result.getList().get(0).getCityName());
        assertEquals(15, result.getList().get(0).getOccupationCount());
    }

    @Test
    void getCityHeatRanking_empty() {
        when(cityOccupationMapper.selectCityHeatRankingPage(0, 10)).thenReturn(Collections.emptyList());
        when(cityOccupationMapper.selectCityHeatRankingTotal()).thenReturn(0L);

        PageResult<CityHeatRankingResponse> result = mapService.getCityHeatRanking(1, 10);

        assertTrue(result.getList().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getTeamOccupationRanking_success() {
        Map<String, Object> row1 = Map.of(
                "teamId", 1L,
                "teamName", "诗词小队",
                "occupiedCityCount", 10L,
                "totalPoints", 100L
        );
        when(cityOccupationMapper.selectTeamOccupationRankingPage(0, 10)).thenReturn(List.of(row1));
        when(cityOccupationMapper.selectTeamOccupationRankingTotal()).thenReturn(1L);

        PageResult<TeamOccupationRankingResponse> result = mapService.getTeamOccupationRanking(1, 10);

        assertEquals(1, result.getList().size());
        assertEquals("诗词小队", result.getList().get(0).getTeamName());
        assertEquals(10, result.getList().get(0).getOccupiedCityCount());
        assertEquals(100, result.getList().get(0).getTotalPoints());
    }

    @Test
    void getTeamOccupationRanking_empty() {
        when(cityOccupationMapper.selectTeamOccupationRankingPage(0, 10)).thenReturn(Collections.emptyList());
        when(cityOccupationMapper.selectTeamOccupationRankingTotal()).thenReturn(0L);

        PageResult<TeamOccupationRankingResponse> result = mapService.getTeamOccupationRanking(1, 10);

        assertTrue(result.getList().isEmpty());
    }
}
