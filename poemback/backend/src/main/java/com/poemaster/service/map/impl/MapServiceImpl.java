package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.CityHeatRankingResponse;
import com.poemaster.dto.map.CityResponse;
import com.poemaster.dto.map.RankingResponse;
import com.poemaster.dto.map.TeamOccupationRankingResponse;
import com.poemaster.dto.map.UnlockRequest;
import com.poemaster.entity.map.CityOccupation;
import com.poemaster.entity.map.CityPoetry;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.entity.map.Team;
import com.poemaster.entity.map.TeamMember;
import com.poemaster.mapper.map.CityOccupationMapper;
import com.poemaster.mapper.map.CityPoetryMapper;
import com.poemaster.mapper.map.TeamMapper;
import com.poemaster.mapper.map.TeamMemberMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.map.MapService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final CityPoetryMapper cityPoetryMapper;
    private final CityOccupationMapper cityOccupationMapper;
    private final UserMapper userMapper;
    private final TeamMemberMapper teamMemberMapper;
    private final TeamMapper teamMapper;

    @Override
    public List<CityResponse> listCities(Long userId) {
        List<CityPoetry> cities = cityPoetryMapper.selectList(
                new LambdaQueryWrapper<CityPoetry>()
                        .eq(CityPoetry::getDeleted, 0));
        final java.util.Set<Long> occupiedCityIdSet;
        if (userId != null) {
            occupiedCityIdSet = cityOccupationMapper.selectList(
                            new LambdaQueryWrapper<CityOccupation>()
                                    .eq(CityOccupation::getUserId, userId)
                                    .eq(CityOccupation::getDeleted, 0))
                    .stream()
                    .map(CityOccupation::getCityPoetryId)
                    .collect(Collectors.toSet());
        } else {
            occupiedCityIdSet = java.util.Collections.emptySet();
        }
        return cities.stream()
                .map(c -> convertToResponse(c, occupiedCityIdSet))
                .collect(Collectors.toList());
    }

    @Override
    public CityResponse getCityDetail(Long userId, Long cityId) {
        CityPoetry city = cityPoetryMapper.selectById(cityId);
        if (city == null || city.getDeleted() == 1) {
            throw new BusinessException("城市不存在");
        }
        boolean isUnlocked = false;
        if (userId != null) {
            Long count = cityOccupationMapper.selectCount(
                    new LambdaQueryWrapper<CityOccupation>()
                            .eq(CityOccupation::getCityPoetryId, cityId)
                            .eq(CityOccupation::getUserId, userId)
                            .eq(CityOccupation::getDeleted, 0));
            isUnlocked = count > 0;
        }
        return convertToResponse(city, isUnlocked);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockCity(Long userId, Long cityId, UnlockRequest request) {
        CityPoetry city = validateCityForUnlock(cityId, request);
        recordOccupation(userId, cityId, city);
    }

    private CityPoetry validateCityForUnlock(Long cityId, UnlockRequest request) {
        CityPoetry city = cityPoetryMapper.selectById(cityId);
        if (city == null || city.getDeleted() == 1) {
            throw new BusinessException("城市不存在");
        }
        if (city.getLatitude() == null || city.getLongitude() == null) {
            throw new BusinessException("城市坐标信息缺失");
        }
        double distance = haversine(
                request.getLatitude().doubleValue(),
                request.getLongitude().doubleValue(),
                city.getLatitude().doubleValue(),
                city.getLongitude().doubleValue()
        );
        int radius = city.getUnlockRadiusMeters() != null ? city.getUnlockRadiusMeters() : 5000;
        if (distance > radius) {
            throw new BusinessException("距离城市中心过远，无法解锁");
        }
        return city;
    }

    private void recordOccupation(Long userId, Long cityId, CityPoetry city) {
        Long count = cityOccupationMapper.selectCount(
                new LambdaQueryWrapper<CityOccupation>()
                        .eq(CityOccupation::getCityPoetryId, cityId)
                        .eq(CityOccupation::getUserId, userId)
                        .eq(CityOccupation::getDeleted, 0));
        if (count > 0) {
            throw new BusinessException("该城市已被您占领");
        }

        TeamMember teamMember = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, userId)
                        .eq(TeamMember::getDeleted, 0));
        Long teamId = teamMember != null ? teamMember.getTeamId() : null;

        int pointsEarned = 10;
        CityOccupation occupation = new CityOccupation();
        occupation.setCityPoetryId(cityId);
        occupation.setUserId(userId);
        occupation.setTeamId(teamId);
        occupation.setOccupiedAt(LocalDateTime.now());
        occupation.setPointsEarned(pointsEarned);
        cityOccupationMapper.insert(occupation);

        addTeamPoints(teamId, pointsEarned);
    }

    private void addTeamPoints(Long teamId, int pointsEarned) {
        if (teamId == null) {
            return;
        }
        Team team = teamMapper.selectById(teamId);
        if (team != null && team.getDeleted() == 0) {
            team.setTotalPoints((team.getTotalPoints() != null ? team.getTotalPoints() : 0) + pointsEarned);
            teamMapper.updateById(team);
        }
    }

    @Override
    public PageResult<RankingResponse> getPersonalRanking(int page, int size) {
        // 使用数据库聚合分页，避免全表加载到内存
        List<Map<String, Object>> rows = cityOccupationMapper.selectRankingPage((page - 1) * size, size);
        long total = cityOccupationMapper.selectRankingTotal();

        // 批量查询用户昵称，避免 N+1
        List<Long> userIds = rows.stream()
                .map(r -> ((Number) r.get("userId")).longValue())
                .distinct()
                .toList();
        Map<Long, User> userMap;
        if (userIds.isEmpty()) {
            userMap = Map.of();
        } else {
            userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
        }

        List<RankingResponse> rankings = rows.stream().map(row -> {
            RankingResponse r = new RankingResponse();
            Long userId = ((Number) row.get("userId")).longValue();
            r.setUserId(userId);
            User user = userMap.get(userId);
            r.setNickname(user != null ? user.getNickname() : "未知用户");
            r.setOccupiedCount(((Number) row.get("occupiedCount")).intValue());
            r.setTotalPoints(((Number) row.get("totalPoints")).intValue());
            return r;
        }).toList();

        return PageResult.of(rankings, total, page, size);
    }

    @Override
    public PageResult<CityHeatRankingResponse> getCityHeatRanking(int page, int size) {
        List<Map<String, Object>> rows = cityOccupationMapper.selectCityHeatRankingPage((page - 1) * size, size);
        long total = cityOccupationMapper.selectCityHeatRankingTotal();

        List<CityHeatRankingResponse> rankings = rows.stream().map(row -> {
            CityHeatRankingResponse r = new CityHeatRankingResponse();
            r.setCityId(((Number) row.get("cityId")).longValue());
            r.setCityName((String) row.get("cityName"));
            r.setOccupationCount(((Number) row.get("occupationCount")).intValue());
            return r;
        }).toList();

        return PageResult.of(rankings, total, page, size);
    }

    @Override
    public PageResult<TeamOccupationRankingResponse> getTeamOccupationRanking(int page, int size) {
        List<Map<String, Object>> rows = cityOccupationMapper.selectTeamOccupationRankingPage((page - 1) * size, size);
        long total = cityOccupationMapper.selectTeamOccupationRankingTotal();

        List<TeamOccupationRankingResponse> rankings = rows.stream().map(row -> {
            TeamOccupationRankingResponse r = new TeamOccupationRankingResponse();
            r.setTeamId(((Number) row.get("teamId")).longValue());
            r.setTeamName((String) row.get("teamName"));
            r.setOccupiedCityCount(((Number) row.get("occupiedCityCount")).intValue());
            r.setTotalPoints(((Number) row.get("totalPoints")).intValue());
            return r;
        }).toList();

        return PageResult.of(rankings, total, page, size);
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // 地球半径（米）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private CityResponse convertToResponse(CityPoetry city, java.util.Set<Long> occupiedCityIds) {
        boolean isUnlocked = occupiedCityIds.contains(city.getId());
        return convertToResponse(city, isUnlocked);
    }

    private CityResponse convertToResponse(CityPoetry city, boolean isUnlocked) {
        CityResponse response = new CityResponse();
        BeanUtils.copyProperties(city, response);
        response.setIsUnlocked(isUnlocked);
        return response;
    }
}
