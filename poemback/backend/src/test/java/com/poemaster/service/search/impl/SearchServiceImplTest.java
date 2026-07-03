package com.poemaster.service.search.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.entity.search.SearchHistory;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.mapper.search.SearchHistoryMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceImplTest {

    @Mock
    private PoetryMapper poetryMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PostMapper postMapper;

    @Mock
    private SearchHistoryMapper searchHistoryMapper;

    @InjectMocks
    private SearchServiceImpl searchService;

    @Test
    void search_emptyKeyword_returnsEmptyResult() {
        var result = searchService.search(1L, "", "all", 1, 10);
        assertNotNull(result);
        assertNull(result.getPoetryList());
        assertNull(result.getUserList());
        assertNull(result.getPostList());
    }

    @Test
    void search_poetryType_queriesPoetryMapper() {
        Poetry p = new Poetry();
        p.setId(1L);
        p.setTitle("春望");
        Page<Poetry> page = new Page<>(1, 10);
        page.setRecords(List.of(p));
        when(poetryMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = searchService.search(1L, "春", "poetry", 1, 10);

        assertEquals(1, result.getPoetryList().size());
        verify(poetryMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        verify(searchHistoryMapper).insert(any(SearchHistory.class));
    }

    @Test
    void search_userType_queriesUserMapper() {
        User u = new User();
        u.setId(1L);
        u.setUsername("poet001");
        u.setNickname("诗人");
        Page<User> page = new Page<>(1, 10);
        page.setRecords(List.of(u));
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = searchService.search(1L, "poet", "user", 1, 10);

        assertEquals(1, result.getUserList().size());
        verify(userMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void search_postType_queriesPostMapper() {
        Post post = new Post();
        post.setId(1L);
        post.setTitle("读诗有感");
        Page<Post> page = new Page<>(1, 10);
        page.setRecords(List.of(post));
        when(postMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = searchService.search(1L, "诗", "post", 1, 10);

        assertEquals(1, result.getPostList().size());
        verify(postMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void search_allType_queriesAllMappersWithLimit5() {
        Page<Poetry> poetryPage = new Page<>(1, 5);
        poetryPage.setRecords(List.of());
        when(poetryMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(poetryPage);

        Page<User> userPage = new Page<>(1, 5);
        userPage.setRecords(List.of());
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(userPage);

        Page<Post> postPage = new Page<>(1, 5);
        postPage.setRecords(List.of());
        when(postMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(postPage);

        searchService.search(1L, "花", "all", 1, 10);

        verify(poetryMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        verify(userMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        verify(postMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    void suggest_emptyKeyword_returnsEmptyList() {
        var result = searchService.suggest("");
        assertTrue(result.isEmpty());
    }

    @Test
    void suggest_withKeyword_returnsDistinctMatches() {
        Poetry p1 = new Poetry();
        p1.setTitle("春望");
        p1.setAuthor("杜甫");
        when(poetryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(p1));

        var result = searchService.suggest("春");

        assertEquals(1, result.size());
        assertTrue(result.contains("春望"));
    }

    @Test
    void getHistory_returnsDistinctRecentKeywords() {
        SearchHistory h1 = new SearchHistory();
        h1.setId(1L);
        h1.setKeyword("李白");
        h1.setSearchType("poetry");
        h1.setCreatedAt(java.time.LocalDateTime.now());

        SearchHistory h2 = new SearchHistory();
        h2.setId(2L);
        h2.setKeyword("李白");
        h2.setSearchType("poetry");
        h2.setCreatedAt(java.time.LocalDateTime.now().minusMinutes(1));

        when(searchHistoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(h1, h2));

        var result = searchService.getHistory(1L);

        assertEquals(1, result.size());
        assertEquals("李白", result.get(0).getKeyword());
    }

    @Test
    void clearHistory_deletesByUserId() {
        searchService.clearHistory(1L);
        verify(searchHistoryMapper).delete(any(LambdaQueryWrapper.class));
    }
}
