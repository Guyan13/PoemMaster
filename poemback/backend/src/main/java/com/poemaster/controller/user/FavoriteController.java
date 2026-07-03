package com.poemaster.controller.user;

import com.poemaster.dto.Result;
import com.poemaster.dto.user.FavoriteRequest;
import com.poemaster.dto.user.FavoriteResponse;
import com.poemaster.service.user.UserFavoriteService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏控制器。
 */
@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final UserFavoriteService userFavoriteService;

    @PostMapping
    public Result<FavoriteResponse> addFavorite(@Valid @RequestBody FavoriteRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userFavoriteService.addFavorite(userId, request));
    }

    @DeleteMapping("/{favoriteId}")
    public Result<Void> removeFavorite(@PathVariable Long favoriteId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        userFavoriteService.removeFavorite(userId, favoriteId);
        return Result.success(null);
    }
}
