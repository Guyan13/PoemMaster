package com.poemaster.service.search;

import com.poemaster.dto.search.SearchHistoryResponse;
import com.poemaster.dto.search.SearchResult;

import java.util.List;

public interface SearchService {

    /**
     * 全站搜索。已登录用户自动记录搜索历史。
     *
     * @param userId  当前用户ID，可为null（未登录不记录历史）
     * @param keyword 关键词
     * @param type    搜索类型：all|poetry|user|post
     * @param page    页码
     * @param size    每页大小
     */
    SearchResult search(Long userId, String keyword, String type, long page, long size);

    /**
     * 搜索联想。
     */
    List<String> suggest(String keyword);

    /**
     * 获取当前用户搜索历史（最近20条，去重）。
     */
    List<SearchHistoryResponse> getHistory(Long userId);

    /**
     * 清空当前用户搜索历史。
     */
    void clearHistory(Long userId);

    /**
     * 获取热门搜索关键词。
     */
    List<String> getHotKeywords();
}
