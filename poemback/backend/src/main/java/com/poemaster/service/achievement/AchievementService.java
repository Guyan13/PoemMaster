package com.poemaster.service.achievement;

import com.poemaster.dto.achievement.AchievementResponse;
import com.poemaster.dto.achievement.AchievementSummaryResponse;

import java.util.List;

public interface AchievementService {

    List<AchievementResponse> listUserAchievements(Long userId);

    AchievementSummaryResponse getSummary(Long userId);

    void grantAchievement(Long userId, String achievementCode);

    void claimAchievement(Long userId, Long achievementId);
}
