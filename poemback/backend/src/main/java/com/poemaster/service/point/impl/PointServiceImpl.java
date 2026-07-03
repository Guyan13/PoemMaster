package com.poemaster.service.point.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.point.PointLogResponse;
import com.poemaster.entity.point.PointLog;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.point.PointLogMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.point.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final UserMapper userMapper;
    private final PointLogMapper pointLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(Long userId, Integer points, String sourceType, Long sourceId, String description) {
        if (points == null || points <= 0) {
            throw new BusinessException("积分必须大于0");
        }

        // 原子性增加用户积分
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .setSql("total_points = total_points + " + points));

        // 记录流水
        PointLog log = new PointLog();
        log.setUserId(userId);
        log.setPoints(points);
        log.setSourceType(sourceType);
        log.setSourceId(sourceId);
        log.setDescription(description);
        pointLogMapper.insert(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductPoints(Long userId, Integer points, String sourceType, Long sourceId, String description) {
        if (points == null || points <= 0) {
            throw new BusinessException("积分必须大于0");
        }

        // 原子性扣除，利用数据库条件避免超扣
        int affected = userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .ge(User::getTotalPoints, points)
                .setSql("total_points = total_points - " + points));

        if (affected == 0) {
            throw new BusinessException(2004, "积分不足");
        }

        // 记录流水（负数表示消费）
        PointLog log = new PointLog();
        log.setUserId(userId);
        log.setPoints(-points);
        log.setSourceType(sourceType);
        log.setSourceId(sourceId);
        log.setDescription(description);
        pointLogMapper.insert(log);
    }

    @Override
    public Integer getBalance(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user.getTotalPoints() != null ? user.getTotalPoints() : 0;
    }

    @Override
    public IPage<PointLogResponse> getLogs(Long userId, long page, long size) {
        Page<PointLog> pageParam = new Page<>(page, size);
        IPage<PointLog> rawPage = pointLogMapper.selectPage(pageParam,
                new LambdaQueryWrapper<PointLog>()
                        .eq(PointLog::getUserId, userId)
                        .orderByDesc(PointLog::getCreatedAt));
        return rawPage.convert(this::convertToResponse);
    }

    private PointLogResponse convertToResponse(PointLog log) {
        PointLogResponse r = new PointLogResponse();
        r.setId(log.getId());
        r.setPoints(log.getPoints());
        r.setSourceType(log.getSourceType());
        r.setSourceId(log.getSourceId());
        r.setDescription(log.getDescription());
        r.setCreatedAt(log.getCreatedAt());
        return r;
    }
}
