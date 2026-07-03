package com.poemaster.controller.point;

import com.poemaster.dto.Result;
import com.poemaster.dto.point.PointTaskResponse;
import com.poemaster.service.point.PointService;
import com.poemaster.service.point.PointTaskService;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PointControllerTest {

    @Mock
    private PointService pointService;

    @Mock
    private PointTaskService pointTaskService;

    @InjectMocks
    private PointController pointController;

    @Test
    void listTasks_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            when(pointTaskService.listTasks(1L)).thenReturn(Collections.emptyList());

            Result<List<PointTaskResponse>> result = pointController.listTasks();

            assertEquals(200, result.getCode());
            assertTrue(result.getData().isEmpty());
        }
    }

    @Test
    void claimTask_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(pointTaskService).claimTask(1L, 1L);

            Result<Void> result = pointController.claimTask(1L);

            assertEquals(200, result.getCode());
        }
    }
}
