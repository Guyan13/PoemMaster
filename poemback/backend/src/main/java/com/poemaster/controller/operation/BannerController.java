package com.poemaster.controller.operation;

import com.poemaster.dto.Result;
import com.poemaster.dto.operation.BannerResponse;
import com.poemaster.service.operation.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Banner/活动配置控制器（用户端）。
 */
@RestController
@RequestMapping("/api/v1/banners")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @GetMapping
    public Result<List<BannerResponse>> getActiveBanners(
            @RequestParam(required = false) String position) {
        return Result.success(bannerService.getActiveBanners(position));
    }
}
