package com.poemaster.mapper.level;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.level.LeaderboardHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 排行榜历史归档 Mapper。
 */
@Mapper
public interface LeaderboardHistoryMapper extends BaseMapper<LeaderboardHistory> {
}
