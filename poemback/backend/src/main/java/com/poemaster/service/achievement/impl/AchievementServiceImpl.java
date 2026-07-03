package com.poemaster.service.achievement.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.achievement.AchievementResponse;
import com.poemaster.dto.achievement.AchievementSummaryResponse;
import com.poemaster.entity.achievement.Achievement;
import com.poemaster.entity.achievement.UserAchievement;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.achievement.AchievementMapper;
import com.poemaster.mapper.achievement.UserAchievementMapper;
import com.poemaster.service.achievement.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 成就徽章服务实现。
 */
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final AchievementMapper achievementMapper;
    private final UserAchievementMapper userAchievementMapper;

    @Override
    public List<AchievementResponse> listUserAchievements(Long userId) {
        List<Achievement> allAchievements = achievementMapper.selectList(null);
        List<Long> obtainedIds = userAchievementMapper.selectAchievementIdsByUserId(userId);
        Set<Long> obtainedSet = Set.copyOf(obtainedIds);

        return allAchievements.stream().map(ach -> {
            AchievementResponse resp = new AchievementResponse();
            BeanUtils.copyProperties(ach, resp);
            boolean obtained = obtainedSet.contains(ach.getId());
            resp.setObtained(obtained);
            if (obtained) {
                UserAchievement ua = userAchievementMapper.selectOne(
                        new LambdaQueryWrapper<UserAchievement>()
                                .eq(UserAchievement::getUserId, userId)
                                .eq(UserAchievement::getAchievementId, ach.getId()));
                if (ua != null) {
                    resp.setGrantedAt(ua.getGrantedAt());
                }
            }
            return resp;
        }).toList();
    }

    @Override
    public AchievementSummaryResponse getSummary(Long userId) {
        List<AchievementResponse> list = listUserAchievements(userId);
        int obtained = (int) list.stream().filter(AchievementResponse::getObtained).count();
        int totalPoints = list.stream()
                .filter(AchievementResponse::getObtained)
                .mapToInt(AchievementResponse::getPoints)
                .sum();

        AchievementSummaryResponse summary = new AchievementSummaryResponse();
        summary.setTotal(list.size());
        summary.setObtained(obtained);
        summary.setTotalPoints(totalPoints);
        summary.setLatest(list.stream()
                .filter(a -> Boolean.TRUE.equals(a.getObtained()) && a.getGrantedAt() != null)
                .max((a, b) -> a.getGrantedAt().compareTo(b.getGrantedAt()))
                .orElse(null));
        return summary;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void grantAchievement(Long userId, String achievementCode) {
        Achievement achievement = achievementMapper.selectOne(
                new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getCode, achievementCode));
        if (achievement == null) {
            throw new BusinessException(404, "徽章不存在");
        }

        UserAchievement exist = userAchievementMapper.selectOne(
                new LambdaQueryWrapper<UserAchievement>()
                        .eq(UserAchievement::getUserId, userId)
                        .eq(UserAchievement::getAchievementId, achievement.getId()));
        if (exist != null) {
            throw new BusinessException(409, "已获得该徽章");
        }

        UserAchievement ua = new UserAchievement();
        ua.setUserId(userId);
        ua.setAchievementId(achievement.getId());
        ua.setGrantedAt(LocalDateTime.now());
        userAchievementMapper.insert(ua);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimAchievement(Long userId, Long achievementId) {
        Achievement achievement = achievementMapper.selectById(achievementId);
        if (achievement == null) {
            throw new BusinessException("徽章不存在");
        }

        UserAchievement exist = userAchievementMapper.selectOne(
                new LambdaQueryWrapper<UserAchievement>()
                        .eq(UserAchievement::getUserId, userId)
                        .eq(UserAchievement::getAchievementId, achievementId));
        if (exist == null) {
            throw new BusinessException("尚未获得该徽章");
        }
    }
}
