package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.admin.AdminBannerDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.service.admin.AdminBannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 — Banner 配置控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final AdminBannerService adminBannerService;

    @GetMapping
    public Result<PageResult<AdminBannerDTO>> listBanners(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String position) {
        if (size > 100) {
            size = 100;
        }
        return Result.success(adminBannerService.listBanners(page, size, position));
    }

    @GetMapping("/{id}")
    public Result<AdminBannerDTO> getBannerDetail(@PathVariable Long id) {
        return Result.success(adminBannerService.getBannerDetail(id));
    }

    @PostMapping
    public Result<Void> createBanner(@RequestBody AdminBannerDTO dto) {
        adminBannerService.createBanner(dto);
        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody AdminBannerDTO dto) {
        adminBannerService.updateBanner(id, dto);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        adminBannerService.deleteBanner(id);
        return Result.success(null);
    }
}
