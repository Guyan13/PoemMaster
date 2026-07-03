package com.poemaster.service.user;

import com.poemaster.dto.user.RecentActivityResponse;
import com.poemaster.dto.user.UserResponse;
import com.poemaster.dto.user.UserUpdateRequest;

import java.util.List;
import java.util.Map;

/**
 * 用户服务接口。
 */
public interface UserService {

    UserResponse getCurrentUser(Long userId);

    UserResponse updateUser(Long userId, UserUpdateRequest request);

    void updateAvatar(Long userId, String avatarUrl);

    UserResponse getUserById(Long userId);

    List<RecentActivityResponse> getRecentActivity(Long userId);

    Map<String, Object> getMyRankings(Long userId, Integer level, String regionType, String regionCode);
}
