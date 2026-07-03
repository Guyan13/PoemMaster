package com.poemaster.mapper.poetry;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.poetry.FlowerCommand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface FlowerCommandMapper extends BaseMapper<FlowerCommand> {

    @Select("SELECT user_id as userId, COALESCE(SUM(score), 0) as totalScore " +
            "FROM poemaster_flower_command WHERE deleted = 0 " +
            "GROUP BY user_id ORDER BY totalScore DESC LIMIT 20")
    List<Map<String, Object>> selectRanking();
}
