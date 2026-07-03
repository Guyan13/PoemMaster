package com.poemaster.service.user;

import com.poemaster.dto.user.UserSettingsRequest;
import com.poemaster.dto.user.UserSettingsResponse;

public interface UserSettingsService {

    UserSettingsResponse getSettings(Long userId);

    void updateSettings(Long userId, UserSettingsRequest request);
}
