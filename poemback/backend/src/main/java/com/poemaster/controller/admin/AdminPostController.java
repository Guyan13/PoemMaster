package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.admin.AdminPostDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.service.admin.AdminPostService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 — 内容审核控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/posts")
@RequiredArgsConstructor
public class AdminPostController {

    private final AdminPostService adminPostService;

    @GetMapping
    public Result<PageResult<AdminPostDTO>> listPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        if (size > 100) {
            size = 100;
        }
        return Result.success(adminPostService.listPosts(page, size, status));
    }

    @PutMapping("/{postId}/review")
    public Result<Void> reviewPost(
            @PathVariable Long postId,
            @RequestParam String action,
            @RequestParam(required = false) String remark) {
        Long reviewerId = SecurityUtil.getCurrentUserIdOrThrow();
        adminPostService.reviewPost(postId, action, remark, reviewerId);
        return Result.success(null);
    }
}
