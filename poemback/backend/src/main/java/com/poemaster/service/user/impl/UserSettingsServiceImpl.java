package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.user.UserSettingsRequest;
import com.poemaster.dto.user.UserSettingsResponse;
import com.poemaster.entity.user.UserSettings;
import com.poemaster.mapper.user.UserSettingsMapper;
import com.poemaster.service.user.UserSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户设置服务实现。
 */
@Service
@RequiredArgsConstructor
public class UserSettingsServiceImpl implements UserSettingsService {

    private final UserSettingsMapper userSettingsMapper;

    @Override
    public UserSettingsResponse getSettings(Long userId) {
        UserSettings settings = userSettingsMapper.selectOne(
                new LambdaQueryWrapper<UserSettings>()
                        .eq(UserSettings::getUserId, userId));
        if (settings == null) {
            settings = createDefaultSettings(userId);
        }
        UserSettingsResponse response = new UserSettingsResponse();
        BeanUtils.copyProperties(settings, response);
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSettings(Long userId, UserSettingsRequest request) {
        UserSettings settings = userSettingsMapper.selectOne(
                new LambdaQueryWrapper<UserSettings>()
                        .eq(UserSettings::getUserId, userId));
        if (settings == null) {
            settings = createDefaultSettings(userId);
        }

        applyIfNotNull(request.getNotificationComment(), settings::setNotificationComment);
        applyIfNotNull(request.getNotificationLike(), settings::setNotificationLike);
        applyIfNotNull(request.getNotificationSystem(), settings::setNotificationSystem);
        applyIfNotNull(request.getNotificationMessage(), settings::setNotificationMessage);
        applyIfNotNull(request.getPrivacyProfileVisible(), settings::setPrivacyProfileVisible);
        applyIfNotNull(request.getPrivacyFollowListVisible(), settings::setPrivacyFollowListVisible);
        applyIfNotNull(request.getPrivacyRecordVisible(), settings::setPrivacyRecordVisible);
        applyIfNotNull(request.getTheme(), settings::setTheme);
        applyIfNotNull(request.getFontSize(), settings::setFontSize);
        applyIfNotNull(request.getLanguage(), settings::setLanguage);

        userSettingsMapper.updateById(settings);
    }

    private <T> void applyIfNotNull(T value, java.util.function.Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private UserSettings createDefaultSettings(Long userId) {
        UserSettings settings = new UserSettings();
        settings.setUserId(userId);
        settings.setNotificationComment(true);
        settings.setNotificationLike(true);
        settings.setNotificationSystem(true);
        settings.setNotificationMessage(true);
        settings.setPrivacyProfileVisible(true);
        settings.setPrivacyFollowListVisible(true);
        settings.setPrivacyRecordVisible(true);
        settings.setTheme("light");
        settings.setFontSize("medium");
        settings.setLanguage("zh-CN");
        userSettingsMapper.insert(settings);
        return settings;
    }
}
