package com.poemaster.mapper.achievement;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.achievement.UserAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserAchievementMapper extends BaseMapper<UserAchievement> {

    @Select("SELECT achievement_id FROM poemaster_user_achievement WHERE user_id = #{userId} AND deleted = 0")
    List<Long> selectAchievementIdsByUserId(@Param("userId") Long userId);
}
