package com.poemaster.controller.recommend;

import com.poemaster.dto.Result;
import com.poemaster.dto.recommend.DailyRecommendResponse;
import com.poemaster.service.recommend.DailyRecommendService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日推荐控制器。
 */
@RestController
@RequestMapping("/api/v1/recommends")
@RequiredArgsConstructor
public class DailyRecommendController {

    private final DailyRecommendService dailyRecommendService;

    @GetMapping("/daily")
    public Result<List<DailyRecommendResponse>> getDailyRecommends(
            @RequestParam(required = false) String date) {
        SecurityUtil.getCurrentUserIdOrThrow();
        LocalDate queryDate = date != null && !date.isBlank() ? LocalDate.parse(date) : null;
        return Result.success(dailyRecommendService.getDailyRecommends(queryDate));
    }
}
