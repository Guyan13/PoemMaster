package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.user.UserSettingsRequest;
import com.poemaster.dto.user.UserSettingsResponse;
import com.poemaster.entity.user.UserSettings;
import com.poemaster.mapper.user.UserSettingsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserSettingsServiceImplTest {

    @Mock
    private UserSettingsMapper userSettingsMapper;

    @InjectMocks
    private UserSettingsServiceImpl userSettingsService;

    @Test
    void getSettings_existing_returnsSettings() {
        UserSettings settings = new UserSettings();
        settings.setUserId(1L);
        settings.setNotificationComment(true);
        settings.setTheme("dark");

        when(userSettingsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(settings);

        UserSettingsResponse response = userSettingsService.getSettings(1L);

        assertNotNull(response);
        assertTrue(response.getNotificationComment());
        assertEquals("dark", response.getTheme());
    }

    @Test
    void getSettings_notExisting_createsDefault() {
        when(userSettingsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        UserSettingsResponse response = userSettingsService.getSettings(1L);

        assertNotNull(response);
        assertTrue(response.getNotificationComment());
        assertEquals("light", response.getTheme());
        assertEquals("zh-CN", response.getLanguage());
        verify(userSettingsMapper).insert(any(UserSettings.class));
    }

    @Test
    void updateSettings_partialUpdate_success() {
        UserSettings settings = new UserSettings();
        settings.setId(1L);
        settings.setUserId(1L);
        settings.setNotificationComment(true);
        settings.setTheme("light");

        when(userSettingsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(settings);

        UserSettingsRequest request = new UserSettingsRequest();
        request.setTheme("dark");
        request.setNotificationComment(false);

        userSettingsService.updateSettings(1L, request);

        assertEquals("dark", settings.getTheme());
        assertFalse(settings.getNotificationComment());
        verify(userSettingsMapper).updateById(settings);
    }

    @Test
    void updateSettings_notExisting_createsDefaultThenUpdates() {
        when(userSettingsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        UserSettingsRequest request = new UserSettingsRequest();
        request.setLanguage("en-US");

        userSettingsService.updateSettings(1L, request);

        verify(userSettingsMapper).insert(any(UserSettings.class));
        verify(userSettingsMapper).updateById(any(UserSettings.class));
    }
}
