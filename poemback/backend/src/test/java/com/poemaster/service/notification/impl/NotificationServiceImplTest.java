package com.poemaster.service.notification.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.poemaster.dto.notification.NotificationResponse;
import com.poemaster.entity.notification.Notification;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.notification.NotificationMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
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
class NotificationServiceImplTest {

    @BeforeAll
    static void initLambdaCache() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Notification.class);
    }

    @Mock
    private NotificationMapper notificationMapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void sendNotification_insertsNotification() {
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        notificationService.sendNotification(1L, "like", "有人点赞了你", "用户B点赞了你的帖子", "post", 10L);

        verify(notificationMapper).insert(any(Notification.class));
    }

    @Test
    void listNotifications_returnsPagedResult() {
        Page<Notification> page = new Page<>(1, 10);
        page.setTotal(1);
        Notification n = new Notification();
        n.setId(1L);
        n.setTitle("测试通知");
        page.setRecords(java.util.List.of(n));

        when(notificationMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        IPage<NotificationResponse> result = notificationService.listNotifications(1L, 1, 10);

        assertEquals(1, result.getTotal());
        assertEquals("测试通知", result.getRecords().get(0).getTitle());
    }

    @Test
    void markRead_existingNotification_updatesToRead() {
        Notification n = new Notification();
        n.setId(1L);
        n.setUserId(1L);
        n.setIsRead(false);
        when(notificationMapper.selectById(1L)).thenReturn(n);
        when(notificationMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(1);

        notificationService.markRead(1L, 1L);

        verify(notificationMapper).update(eq(null), any(LambdaUpdateWrapper.class));
    }

    @Test
    void markRead_notificationNotFound_throwsBusinessException() {
        when(notificationMapper.selectById(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> notificationService.markRead(1L, 1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void markRead_notificationBelongsToOtherUser_throwsBusinessException() {
        Notification n = new Notification();
        n.setId(1L);
        n.setUserId(2L);
        when(notificationMapper.selectById(1L)).thenReturn(n);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> notificationService.markRead(1L, 1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void markAllRead_updatesAllUnreadForUser() {
        when(notificationMapper.update(eq(null), any(LambdaUpdateWrapper.class))).thenReturn(3);

        notificationService.markAllRead(1L);

        verify(notificationMapper).update(eq(null), any(LambdaUpdateWrapper.class));
    }

    @Test
    void getUnreadCount_returnsCount() {
        when(notificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        Long count = notificationService.getUnreadCount(1L);

        assertEquals(5L, count);
    }
}
