package com.poemaster.mapper.map;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.map.CityOccupation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CityOccupationMapper extends BaseMapper<CityOccupation> {

    @Select("SELECT user_id as userId, COUNT(*) as occupiedCount, SUM(points_earned) as totalPoints " +
            "FROM poemaster_city_occupation WHERE deleted = 0 " +
            "GROUP BY user_id ORDER BY occupiedCount DESC, totalPoints DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> selectRankingPage(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(DISTINCT user_id) FROM poemaster_city_occupation WHERE deleted = 0")
    long selectRankingTotal();

    @Select("SELECT cpo.id as cityId, cpo.city_name as cityName, COUNT(*) as occupationCount " +
            "FROM poemaster_city_occupation co " +
            "JOIN poemaster_city_poetry cpo ON co.city_poetry_id = cpo.id " +
            "WHERE co.deleted = 0 AND cpo.deleted = 0 " +
            "GROUP BY cpo.id, cpo.city_name " +
            "ORDER BY occupationCount DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> selectCityHeatRankingPage(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(DISTINCT cpo.id) " +
            "FROM poemaster_city_occupation co " +
            "JOIN poemaster_city_poetry cpo ON co.city_poetry_id = cpo.id " +
            "WHERE co.deleted = 0 AND cpo.deleted = 0")
    long selectCityHeatRankingTotal();

    @Select("SELECT t.id as teamId, t.name as teamName, COUNT(DISTINCT co.city_poetry_id) as occupiedCityCount, t.total_points as totalPoints " +
            "FROM poemaster_team t " +
            "LEFT JOIN poemaster_city_occupation co ON t.id = co.team_id AND co.deleted = 0 " +
            "WHERE t.deleted = 0 " +
            "GROUP BY t.id, t.name, t.total_points " +
            "ORDER BY occupiedCityCount DESC, t.total_points DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<Map<String, Object>> selectTeamOccupationRankingPage(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM poemaster_team WHERE deleted = 0")
    long selectTeamOccupationRankingTotal();
}
