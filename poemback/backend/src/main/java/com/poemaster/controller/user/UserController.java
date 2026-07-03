package com.poemaster.controller.user;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.PostResponse;
import com.poemaster.dto.poetry.CreationRequest;
import com.poemaster.dto.poetry.CreationResponse;
import com.poemaster.dto.poetry.CreationUpdateRequest;
import com.poemaster.dto.user.*;
import com.poemaster.service.achievement.AchievementService;
import com.poemaster.service.interaction.PostService;
import com.poemaster.service.oss.OssService;
import com.poemaster.service.poetry.PoetryCreationService;
import com.poemaster.service.user.IdentityVerifyService;
import com.poemaster.service.user.UserFavoriteService;
import com.poemaster.service.user.UserFollowService;
import com.poemaster.service.user.UserService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 用户控制器。
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserFollowService userFollowService;
    private final UserFavoriteService userFavoriteService;
    private final IdentityVerifyService identityVerifyService;
    private final PoetryCreationService poetryCreationService;
    private final PostService postService;
    private final AchievementService achievementService;
    private final OssService ossService;

    @GetMapping("/me")
    public Result<UserResponse> getCurrentUser() {
        Long userId = com.poemaster.util.SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userService.getCurrentUser(userId));
    }

    @PutMapping("/me")
    public Result<UserResponse> updateCurrentUser(@Valid @RequestBody UserUpdateRequest request) {
        Long userId = com.poemaster.util.SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userService.updateUser(userId, request));
    }

    @GetMapping("/{userId}")
    public Result<UserResponse> getUserById(@PathVariable Long userId) {
        return Result.success(userService.getUserById(userId));
    }

    @PostMapping("/{userId}/follow")
    public Result<Void> follow(@PathVariable Long userId) {
        Long followerId = SecurityUtil.getCurrentUserIdOrThrow();
        userFollowService.follow(followerId, userId);
        return Result.success(null);
    }

    @DeleteMapping("/{userId}/follow")
    public Result<Void> unfollow(@PathVariable Long userId) {
        Long followerId = SecurityUtil.getCurrentUserIdOrThrow();
        userFollowService.unfollow(followerId, userId);
        return Result.success(null);
    }

    @GetMapping("/me/followers")
    public Result<PageResult<FollowResponse>> listFollowers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userFollowService.listFollowers(userId, page, size));
    }

    @GetMapping("/me/following")
    public Result<PageResult<FollowResponse>> listFollowing(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userFollowService.listFollowing(userId, page, size));
    }

    @GetMapping("/me/favorites")
    public Result<PageResult<FavoriteResponse>> listMyFavorites(
            @RequestParam(required = false) String targetType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userFavoriteService.listMyFavorites(userId, targetType, page, size));
    }

    @PostMapping("/me/identity-verify")
    public Result<Void> submitIdentityVerify(@Valid @RequestBody IdentityVerifyRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        identityVerifyService.submitVerify(userId, request);
        return Result.success(null);
    }

    @GetMapping("/me/identity-verify/status")
    public Result<IdentityVerifyResponse> getIdentityVerifyStatus() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(identityVerifyService.getVerifyStatus(userId));
    }

    @GetMapping("/me/creations")
    public Result<List<CreationResponse>> getMyCreations() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.listByUser(userId));
    }

    @PostMapping("/me/creations")
    public Result<CreationResponse> createMyCreation(@Valid @RequestBody CreationRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.create(userId, request));
    }

    @PostMapping("/me/avatar")
    public Result<Map<String, String>> uploadAvatar(
            @RequestParam("avatar") MultipartFile file) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        if (file == null || file.isEmpty()) {
            throw new com.poemaster.exception.BusinessException("头像文件不能为空");
        }
        String ext = getFileExtension(file.getOriginalFilename());
        String objectKey = String.format("avatar/%d/%s/%s.%s",
                userId,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM")),
                UUID.randomUUID().toString().replace("-", ""),
                ext);
        try {
            String url = ossService.upload(objectKey, file.getInputStream(), file.getSize(), file.getContentType());
            userService.updateAvatar(userId, url);
            return Result.success(Map.of("avatarUrl", url));
        } catch (IOException e) {
            throw new com.poemaster.exception.BusinessException("头像上传失败: " + e.getMessage());
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

    @GetMapping("/me/posts")
    public Result<PageResult<PostResponse>> getMyPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(postService.getMyPosts(userId, page, size));
    }

    @GetMapping("/me/recent-activity")
    public Result<List<RecentActivityResponse>> getRecentActivity() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userService.getRecentActivity(userId));
    }

    @PostMapping("/me/achievements/{id}/claim")
    public Result<Void> claimAchievement(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        achievementService.claimAchievement(userId, id);
        return Result.success(null);
    }

    @GetMapping("/me/rankings")
    public Result<Object> getMyRankings(
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) String regionType,
            @RequestParam(required = false) String regionCode) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(userService.getMyRankings(userId, level, regionType, regionCode));
    }

    @PutMapping("/me/creations/{id}")
    public Result<CreationResponse> updateMyCreation(@PathVariable Long id,
                                                      @Valid @RequestBody CreationUpdateRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.updateCreation(userId, id, request));
    }

    @DeleteMapping("/me/creations/{id}")
    public Result<Void> deleteMyCreation(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        poetryCreationService.deleteCreation(userId, id);
        return Result.success(null);
    }
}
