package com.poemaster.service.search;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.entity.search.SearchHistory;

import java.util.List;

/**
 * @author PoemasterTeam
 */
public interface SearchHistoryService {

    /**
     * 记录搜索历史。
     * @param userId ID
     * @param keyword 关键词
     * @param searchType 搜索类型
     */
    void recordSearch(Long userId, String keyword, String searchType);

    /**
     * 分页查询个人搜索历史。
     * @param userId ID
     * @param page page
     * @param size size
     * @return 分页结果
     */
    IPage<SearchHistory> listHistory(Long userId, long page, long size);

    /**
     * 清空搜索历史。
     * @param userId ID
     */
    void clearHistory(Long userId);

    /**
     * 获取热搜榜（按关键词搜索次数倒序）。
     * @param limit limit
     * @return 列表
     */
    List<String> listHotKeywords(int limit);
}
