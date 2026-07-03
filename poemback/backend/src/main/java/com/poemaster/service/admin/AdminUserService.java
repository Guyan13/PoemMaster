package com.poemaster.service.admin;

import com.poemaster.dto.admin.AdminUserDTO;
import com.poemaster.dto.common.PageResult;

/**
 * 管理后台 — 用户管理服务。
 */
public interface AdminUserService {

    PageResult<AdminUserDTO> listUsers(int page, int size, String keyword, Integer status);

    void updateUserStatus(Long userId, Integer status);

    AdminUserDTO getUserDetail(Long userId);
}
