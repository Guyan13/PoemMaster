package com.poemaster.service.user.impl;

import com.poemaster.dto.user.RecentActivityResponse;
import com.poemaster.dto.user.UserResponse;
import com.poemaster.dto.user.UserUpdateRequest;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 用户服务实现。
 * 为什么用 RequiredArgsConstructor：构造器注入是Spring推荐的方式，避免 @Autowired 字段注入的单元测试困难。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public UserResponse getCurrentUser(Long userId) {
        return convertToResponse(userMapper.selectById(userId));
    }

    @Override
    public UserResponse updateUser(Long userId, UserUpdateRequest request) {
        User user = new User();
        user.setId(userId);
        BeanUtils.copyProperties(request, user);
        userMapper.updateById(user);
        return getCurrentUser(userId);
    }

    @Override
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = new User();
        user.setId(userId);
        user.setAvatarUrl(avatarUrl);
        userMapper.updateById(user);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        return convertToResponse(userMapper.selectById(userId));
    }

    @Override
    public List<RecentActivityResponse> getRecentActivity(Long userId) {
        return Collections.emptyList();
    }

    @Override
    public Map<String, Object> getMyRankings(Long userId, Integer level, String regionType, String regionCode) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Map.of("error", "用户不存在");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", userId);
        result.put("nickname", user.getNickname());
        result.put("level", user.getLevel() != null ? user.getLevel() : 1);
        result.put("levelType", user.getLevelType());
        result.put("totalPoints", user.getTotalPoints() != null ? user.getTotalPoints() : 0);
        result.put("rank", 0);
        result.put("totalUsers", 0);
        return result;
    }

    private UserResponse convertToResponse(User user) {
        if (user == null) {
            return null;
        }
        UserResponse response = new UserResponse();
        BeanUtils.copyProperties(user, response);
        return response;
    }
}
