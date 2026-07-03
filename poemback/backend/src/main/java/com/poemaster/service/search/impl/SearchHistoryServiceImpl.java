package com.poemaster.service.search.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.search.SearchHistory;
import com.poemaster.mapper.search.SearchHistoryMapper;
import com.poemaster.service.search.SearchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author PoemasterTeam
 */
@Service
@RequiredArgsConstructor
public class SearchHistoryServiceImpl implements SearchHistoryService {

    private final SearchHistoryMapper searchHistoryMapper;

    @Override
    public void recordSearch(Long userId, String keyword, String searchType) {
        SearchHistory history = new SearchHistory();
        history.setUserId(userId);
        history.setKeyword(keyword.trim());
        history.setSearchType(searchType);
        searchHistoryMapper.insert(history);
    }

    @Override
    public IPage<SearchHistory> listHistory(Long userId, long page, long size) {
        LambdaQueryWrapper<SearchHistory> wrapper = new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getDeleted, 0)
                .eq(SearchHistory::getUserId, userId)
                .orderByDesc(SearchHistory::getCreatedAt);
        return searchHistoryMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void clearHistory(Long userId) {
        searchHistoryMapper.delete(
                new LambdaQueryWrapper<SearchHistory>()
                        .eq(SearchHistory::getUserId, userId));
    }

    @Override
    public List<String> listHotKeywords(int limit) {
        return searchHistoryMapper.selectHotKeywords(limit);
    }
}
