package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminUserDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.admin.AdminUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理后台 — 用户管理服务实现。
 * 直接依赖 UserMapper，不通过现有 UserService，避免循环依赖。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;

    @Override
    public PageResult<AdminUserDTO> listUsers(int page, int size, String keyword, Integer status) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0)
                .orderByDesc(User::getCreatedAt);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or()
                    .like(User::getNickname, keyword)
                    .or()
                    .like(User::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        List<AdminUserDTO> list = result.getRecords().stream()
                .map(this::convertToDTO)
                .toList();
        return PageResult.of(list, result.getTotal(), page, size);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getDeleted() != 0) {
            throw new BusinessException("用户不存在");
        }
        if (status != 0 && status != 1) {
            throw new BusinessException("状态值无效");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("管理员更新用户状态: userId={}, status={}", userId, status);
    }

    @Override
    public AdminUserDTO getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getDeleted() != 0) {
            throw new BusinessException("用户不存在");
        }
        return convertToDTO(user);
    }

    private AdminUserDTO convertToDTO(User user) {
        AdminUserDTO dto = new AdminUserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setGender(user.getGender());
        dto.setStatus(user.getStatus());
        dto.setProfessionalLevel(user.getProfessionalLevel());
        dto.setInternationalLevel(user.getInternationalLevel());
        dto.setTotalPoints(user.getTotalPoints());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
