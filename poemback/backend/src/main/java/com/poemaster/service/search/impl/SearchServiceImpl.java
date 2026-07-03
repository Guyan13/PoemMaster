package com.poemaster.service.search.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.search.SearchHistoryResponse;
import com.poemaster.dto.search.SearchResult;
import com.poemaster.dto.user.UserResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.entity.search.SearchHistory;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.mapper.search.SearchHistoryMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.search.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final PoetryMapper poetryMapper;
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final SearchHistoryMapper searchHistoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SearchResult search(Long userId, String keyword, String type, long page, long size) {
        if (!StringUtils.hasText(keyword)) {
            return new SearchResult();
        }

        String searchType = (type == null || type.isBlank()) ? "all" : type;
        recordSearchHistory(userId, keyword, searchType);

        SearchResult result = new SearchResult();
        appendPoetryResults(result, keyword, searchType, page, size);
        appendUserResults(result, keyword, searchType, page, size);
        appendPostResults(result, keyword, searchType, page, size);
        return result;
    }

    private void recordSearchHistory(Long userId, String keyword, String searchType) {
        if (userId != null) {
            SearchHistory history = new SearchHistory();
            history.setUserId(userId);
            history.setKeyword(keyword.trim());
            history.setSearchType(searchType);
            searchHistoryMapper.insert(history);
        }
    }

    private void appendPoetryResults(SearchResult result, String keyword, String searchType, long page, long size) {
        if ("all".equals(searchType) || "poetry".equals(searchType)) {
            long p = "poetry".equals(searchType) ? page : 1;
            long s = "poetry".equals(searchType) ? size : 5;
            Page<Poetry> poetryPage = new Page<>(p, s);
            result.setPoetryList(poetryMapper.selectPage(poetryPage, new LambdaQueryWrapper<Poetry>()
                            .like(Poetry::getTitle, keyword)
                            .or().like(Poetry::getAuthor, keyword)
                            .or().like(Poetry::getContent, keyword))
                    .getRecords());
        }
    }

    private void appendUserResults(SearchResult result, String keyword, String searchType, long page, long size) {
        if ("all".equals(searchType) || "user".equals(searchType)) {
            long p = "user".equals(searchType) ? page : 1;
            long s = "user".equals(searchType) ? size : 5;
            Page<User> userPage = new Page<>(p, s);
            List<User> users = userMapper.selectPage(userPage, new LambdaQueryWrapper<User>()
                            .like(User::getUsername, keyword)
                            .or().like(User::getNickname, keyword))
                    .getRecords();
            result.setUserList(users.stream().map(this::toUserResponse).collect(Collectors.toList()));
        }
    }

    private void appendPostResults(SearchResult result, String keyword, String searchType, long page, long size) {
        if ("all".equals(searchType) || "post".equals(searchType)) {
            long p = "post".equals(searchType) ? page : 1;
            long s = "post".equals(searchType) ? size : 5;
            Page<Post> postPage = new Page<>(p, s);
            result.setPostList(postMapper.selectPage(postPage, new LambdaQueryWrapper<Post>()
                            .like(Post::getTitle, keyword)
                            .or().like(Post::getContent, keyword)
                            .eq(Post::getStatus, "approved"))
                    .getRecords());
        }
    }

    @Override
    public List<String> suggest(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }

        List<Poetry> poetryList = poetryMapper.selectList(new LambdaQueryWrapper<Poetry>()
                .like(Poetry::getTitle, keyword)
                .or().like(Poetry::getAuthor, keyword)
                .last("LIMIT 10"));

        return poetryList.stream()
                .flatMap(p -> List.of(p.getTitle(), p.getAuthor()).stream())
                .distinct()
                .filter(s -> s != null && s.contains(keyword))
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    public List<SearchHistoryResponse> getHistory(Long userId) {
        List<SearchHistory> list = searchHistoryMapper.selectList(
                new LambdaQueryWrapper<SearchHistory>()
                        .eq(SearchHistory::getUserId, userId)
                        .orderByDesc(SearchHistory::getCreatedAt)
                        .last("LIMIT 20"));

        // 按 keyword 去重，保留最新
        return list.stream()
                .collect(Collectors.toMap(SearchHistory::getKeyword, h -> h, (existing, replacement) -> existing))
                .values().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void clearHistory(Long userId) {
        searchHistoryMapper.delete(new LambdaQueryWrapper<SearchHistory>()
                .eq(SearchHistory::getUserId, userId));
    }

    private UserResponse toUserResponse(User user) {
        UserResponse r = new UserResponse();
        r.setId(user.getId());
        r.setUsername(user.getUsername());
        r.setNickname(user.getNickname());
        r.setAvatarUrl(user.getAvatarUrl());
        r.setGender(user.getGender());
        r.setBirthday(user.getBirthday());
        r.setLevel(user.getLevel());
        r.setLevelType(user.getLevelType());
        r.setTotalPoints(user.getTotalPoints());
        return r;
    }

    private SearchHistoryResponse toResponse(SearchHistory h) {
        SearchHistoryResponse r = new SearchHistoryResponse();
        r.setId(h.getId());
        r.setKeyword(h.getKeyword());
        r.setSearchType(h.getSearchType());
        r.setCreatedAt(h.getCreatedAt());
        return r;
    }

    @Override
    public List<String> getHotKeywords() {
        return List.of("李白", "杜甫", "静夜思", "春晓", "登鹳雀楼", "水调歌头", "满江红", "将进酒");
    }
}
