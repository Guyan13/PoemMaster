package com.poemaster.service.user.impl;

import com.poemaster.dto.user.UserResponse;
import com.poemaster.dto.user.UserUpdateRequest;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void getCurrentUser_returnsMappedResponse() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setNickname("Tester");
        user.setLevel(2);

        when(userMapper.selectById(1L)).thenReturn(user);

        UserResponse response = userService.getCurrentUser(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("testuser", response.getUsername());
        assertEquals("Tester", response.getNickname());
        assertEquals(2, response.getLevel());
    }

    @Test
    void getCurrentUser_userNotFound_returnsNull() {
        when(userMapper.selectById(999L)).thenReturn(null);

        UserResponse response = userService.getCurrentUser(999L);

        assertNull(response);
    }

    @Test
    void updateUser_updatesAndReturnsResponse() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setNickname("NewNick");
        request.setAvatarUrl("http://example.com/avatar.png");
        request.setGender(1);
        request.setBirthday(LocalDate.of(2000, 1, 1));

        User existing = new User();
        existing.setId(1L);
        existing.setNickname("OldNick");

        when(userMapper.selectById(1L)).thenReturn(existing);

        UserResponse response = userService.updateUser(1L, request);

        assertNotNull(response);
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void getUserById_returnsMappedResponse() {
        User user = new User();
        user.setId(2L);
        user.setUsername("another");

        when(userMapper.selectById(2L)).thenReturn(user);

        UserResponse response = userService.getUserById(2L);

        assertNotNull(response);
        assertEquals(2L, response.getId());
    }
}
