package com.poemaster.service.search.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.search.SearchHistory;
import com.poemaster.mapper.search.SearchHistoryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchHistoryServiceImplTest {

    @Mock
    private SearchHistoryMapper searchHistoryMapper;

    @InjectMocks
    private SearchHistoryServiceImpl searchHistoryService;

    @Test
    void recordSearch_success() {
        searchHistoryService.recordSearch(1L, "  李白  ", "poetry");

        verify(searchHistoryMapper).insert(argThat(h ->
                h.getUserId().equals(1L) && h.getKeyword().equals("李白") && h.getSearchType().equals("poetry")));
    }

    @Test
    void listHistory_success() {
        SearchHistory history = new SearchHistory();
        history.setId(1L);
        history.setUserId(1L);
        history.setKeyword("李白");

        Page<SearchHistory> page = new Page<>(1, 10);
        page.setRecords(List.of(history));
        page.setTotal(1);

        when(searchHistoryMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = searchHistoryService.listHistory(1L, 1, 10);

        assertEquals(1, result.getTotal());
    }

    @Test
    void clearHistory_success() {
        searchHistoryService.clearHistory(1L);

        verify(searchHistoryMapper).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    void listHotKeywords_success() {
        when(searchHistoryMapper.selectHotKeywords(5)).thenReturn(List.of("李白", "杜甫", "苏轼"));

        List<String> result = searchHistoryService.listHotKeywords(5);

        assertEquals(3, result.size());
        assertEquals("李白", result.get(0));
    }
}
