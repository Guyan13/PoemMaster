package com.poemaster.controller.user;

import com.poemaster.dto.Result;
import com.poemaster.dto.user.UserSettingsRequest;
import com.poemaster.dto.user.UserSettingsResponse;
import com.poemaster.service.user.UserSettingsService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户设置控制器。
 */
@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserSettingsController {

    private final UserSettingsService userSettingsService;

    @GetMapping("/settings")
    public Result<UserSettingsResponse> getSettings() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userSettingsService.getSettings(userId));
    }

    @PutMapping("/settings")
    public Result<Void> updateSettings(@Valid @RequestBody UserSettingsRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        userSettingsService.updateSettings(userId, request);
        return Result.success(null);
    }
}
