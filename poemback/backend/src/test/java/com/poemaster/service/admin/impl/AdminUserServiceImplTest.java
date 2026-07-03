package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminUserDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.admin.AdminUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    private AdminUserService adminUserService;

    @BeforeEach
    void setUp() {
        adminUserService = new AdminUserServiceImpl(userMapper);
    }

    @Test
    void listUsers_success() {
        User u1 = new User();
        u1.setId(1L);
        u1.setUsername("alice");
        u1.setNickname("Alice");
        u1.setStatus(1);
        u1.setDeleted(0);

        Page<User> pageResult = new Page<>(1, 20);
        pageResult.setRecords(List.of(u1));
        pageResult.setTotal(1L);

        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<AdminUserDTO> result = adminUserService.listUsers(1, 20, null, null);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals("alice", result.getList().get(0).getUsername());
        assertEquals(1L, result.getTotal());
    }

    @Test
    void listUsers_withKeywordAndStatus() {
        Page<User> pageResult = new Page<>(1, 20);
        pageResult.setRecords(List.of());
        pageResult.setTotal(0L);
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<AdminUserDTO> result = adminUserService.listUsers(1, 20, "bob", 0);

        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
    }

    @Test
    void updateUserStatus_success() {
        User user = new User();
        user.setId(1L);
        user.setStatus(1);
        user.setDeleted(0);
        when(userMapper.selectById(1L)).thenReturn(user);

        adminUserService.updateUserStatus(1L, 0);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertEquals(0, captor.getValue().getStatus());
    }

    @Test
    void updateUserStatus_userNotFound_throws() {
        when(userMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminUserService.updateUserStatus(1L, 0));
    }

    @Test
    void updateUserStatus_invalidStatus_throws() {
        User user = new User();
        user.setId(1L);
        user.setDeleted(0);
        when(userMapper.selectById(1L)).thenReturn(user);

        assertThrows(BusinessException.class, () -> adminUserService.updateUserStatus(1L, 2));
    }

    @Test
    void getUserDetail_success() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setDeleted(0);
        when(userMapper.selectById(1L)).thenReturn(user);

        AdminUserDTO dto = adminUserService.getUserDetail(1L);

        assertNotNull(dto);
        assertEquals("alice", dto.getUsername());
    }

    @Test
    void getUserDetail_notFound_throws() {
        when(userMapper.selectById(1L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> adminUserService.getUserDetail(1L));
    }
}
