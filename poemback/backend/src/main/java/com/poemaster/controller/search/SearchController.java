package com.poemaster.controller.search;

import com.poemaster.dto.Result;
import com.poemaster.dto.search.SearchHistoryResponse;
import com.poemaster.dto.search.SearchResult;
import com.poemaster.service.search.SearchService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Result<SearchResult> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(searchService.search(userId, keyword, type, page, size));
    }

    @GetMapping("/suggest")
    public Result<List<String>> suggest(@RequestParam String keyword) {
        return Result.success(searchService.suggest(keyword));
    }

    @GetMapping("/history")
    public Result<List<SearchHistoryResponse>> getHistory() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(searchService.getHistory(userId));
    }

    @DeleteMapping("/history")
    public Result<Void> clearHistory() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        searchService.clearHistory(userId);
        return Result.success(null);
    }

    @GetMapping("/hot")
    public Result<List<String>> getHotSearch() {
        return Result.success(searchService.getHotKeywords());
    }
}
