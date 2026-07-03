package com.poemaster.service.point.impl;

import com.poemaster.dto.point.PointTaskResponse;
import com.poemaster.entity.point.PointTask;
import com.poemaster.entity.point.PointTaskClaim;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.point.PointTaskClaimMapper;
import com.poemaster.mapper.point.PointTaskMapper;
import com.poemaster.service.point.PointService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointTaskServiceImplTest {

    @Mock
    private PointTaskMapper pointTaskMapper;

    @Mock
    private PointTaskClaimMapper pointTaskClaimMapper;

    @Mock
    private PointService pointService;

    @InjectMocks
    private PointTaskServiceImpl pointTaskService;

    @Test
    void listTasks_returnsTasks() {
        PointTask task = new PointTask();
        task.setId(1L);
        task.setName("每日签到");
        task.setPoints(10);
        task.setDeleted(0);

        when(pointTaskMapper.selectList(any())).thenReturn(List.of(task));
        when(pointTaskClaimMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<PointTaskResponse> result = pointTaskService.listTasks(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("每日签到", result.get(0).getName());
        assertFalse(result.get(0).getClaimed());
    }

    @Test
    void claimTask_success() {
        PointTask task = new PointTask();
        task.setId(1L);
        task.setName("每日签到");
        task.setPoints(10);
        task.setDeleted(0);

        when(pointTaskMapper.selectById(1L)).thenReturn(task);
        when(pointTaskClaimMapper.selectCount(any())).thenReturn(0L);
        when(pointTaskClaimMapper.insert(any(PointTaskClaim.class))).thenReturn(1);

        pointTaskService.claimTask(1L, 1L);

        verify(pointService).addPoints(eq(1L), eq(10), eq("task"), eq(1L), anyString());
    }

    @Test
    void claimTask_alreadyClaimed_throwsException() {
        PointTask task = new PointTask();
        task.setId(1L);
        task.setName("每日签到");
        task.setPoints(10);
        task.setDeleted(0);

        when(pointTaskMapper.selectById(1L)).thenReturn(task);
        when(pointTaskClaimMapper.selectCount(any())).thenReturn(1L);

        assertThrows(BusinessException.class, () -> pointTaskService.claimTask(1L, 1L));
    }
}
