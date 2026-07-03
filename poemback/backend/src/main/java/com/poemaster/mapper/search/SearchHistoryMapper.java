package com.poemaster.mapper.search;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.search.SearchHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SearchHistoryMapper extends BaseMapper<SearchHistory> {

    @Select("SELECT keyword FROM poemaster_search_history " +
            "WHERE deleted = 0 GROUP BY keyword ORDER BY COUNT(*) DESC LIMIT #{limit}")
    List<String> selectHotKeywords(@Param("limit") int limit);
}
