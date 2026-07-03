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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PointLogMapper pointLogMapper;

    @InjectMocks
    private PointServiceImpl pointService;

    @Test
    void addPoints_positivePoints_updatesUserAndInsertsLog() {
        when(userMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(1);
        when(pointLogMapper.insert(any(PointLog.class))).thenReturn(1);

        pointService.addPoints(1L, 10, "game", 100L, "答题奖励");

        verify(userMapper).update(eq(null), any(LambdaUpdateWrapper.class));
        verify(pointLogMapper).insert(any(PointLog.class));
    }

    @Test
    void addPoints_zeroPoints_throwsBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> pointService.addPoints(1L, 0, "game", 100L, "奖励"));
        assertEquals("积分必须大于0", ex.getMessage());
    }

    @Test
    void addPoints_negativePoints_throwsBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> pointService.addPoints(1L, -5, "game", 100L, "奖励"));
        assertEquals("积分必须大于0", ex.getMessage());
    }

    @Test
    void deductPoints_sufficientPoints_updatesUserAndInsertsNegativeLog() {
        when(userMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(1);
        when(pointLogMapper.insert(any(PointLog.class))).thenReturn(1);

        pointService.deductPoints(1L, 5, "contest", 200L, "报名消耗");

        verify(userMapper).update(eq(null), any(LambdaUpdateWrapper.class));
        verify(pointLogMapper).insert(any(PointLog.class));
    }

    @Test
    void deductPoints_insufficientPoints_throwsBusinessException() {
        when(userMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(0);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> pointService.deductPoints(1L, 100, "contest", 200L, "报名消耗"));
        assertEquals(2004, ex.getCode());
        assertEquals("积分不足", ex.getMessage());
    }

    @Test
    void deductPoints_zeroPoints_throwsBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> pointService.deductPoints(1L, 0, "contest", 200L, "消耗"));
        assertEquals("积分必须大于0", ex.getMessage());
    }

    @Test
    void getBalance_existingUser_returnsPoints() {
        User user = new User();
        user.setId(1L);
        user.setTotalPoints(50);
        when(userMapper.selectById(1L)).thenReturn(user);

        Integer balance = pointService.getBalance(1L);

        assertEquals(50, balance);
    }

    @Test
    void getBalance_userNotFound_throwsBusinessException() {
        when(userMapper.selectById(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> pointService.getBalance(1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void getLogs_returnsPagedResult() {
        Page<PointLog> page = new Page<>(1, 10);
        page.setTotal(1);
        PointLog log = new PointLog();
        log.setId(1L);
        log.setPoints(10);
        page.setRecords(java.util.List.of(log));

        when(pointLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        IPage<PointLogResponse> result = pointService.getLogs(1L, 1, 10);

        assertEquals(1, result.getTotal());
        assertEquals(10, result.getRecords().get(0).getPoints());
    }
}
