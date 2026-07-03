package com.poemaster.mapper.poetry;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.poetry.GuessPoemHistory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GuessPoemHistoryMapper extends BaseMapper<GuessPoemHistory> {
}
