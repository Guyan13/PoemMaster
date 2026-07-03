package com.poemaster.service.message.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.message.PrivateMessageResponse;
import com.poemaster.entity.message.PrivateMessage;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.message.PrivateMessageMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class PrivateMessageServiceImplTest {

    @Mock
    private PrivateMessageMapper privateMessageMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private PrivateMessageServiceImpl privateMessageService;

    @Test
    void sendMessage_success() {
        when(privateMessageMapper.insert(any(PrivateMessage.class))).thenAnswer(inv -> {
            PrivateMessage m = inv.getArgument(0);
            m.setId(1L);
            return 1;
        });
        User user = new User();
        user.setNickname("诗人A");
        when(userMapper.selectById(1L)).thenReturn(user);

        PrivateMessageResponse result = privateMessageService.sendMessage(1L, 2L, "你好");

        assertNotNull(result);
        assertEquals("你好", result.getContent());
        assertEquals("诗人A", result.getFromNickname());
        verify(privateMessageMapper).insert(any(PrivateMessage.class));
    }

    @Test
    void sendMessage_toSelf_throws() {
        assertThrows(BusinessException.class, () -> privateMessageService.sendMessage(1L, 1L, "hello"));
    }

    @Test
    void getConversation_success() {
        PrivateMessage msg = new PrivateMessage();
        msg.setId(1L);
        msg.setFromUserId(2L);
        msg.setToUserId(1L);
        msg.setContent("测试");
        Page<PrivateMessage> page = new Page<>(1, 20);
        page.setRecords(List.of(msg));
        page.setTotal(1);

        when(privateMessageMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);
        when(userMapper.selectById(2L)).thenReturn(new User());

        IPage<PrivateMessageResponse> result = privateMessageService.getConversation(1L, 2L, 1, 20);

        assertEquals(1, result.getTotal());
        assertEquals("测试", result.getRecords().get(0).getContent());
    }

    @Test
    void listConversations_success() {
        PrivateMessage msg = new PrivateMessage();
        msg.setId(1L);
        msg.setFromUserId(2L);
        msg.setToUserId(1L);
        msg.setContent("最新消息");

        when(privateMessageMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(msg));
        when(userMapper.selectById(2L)).thenReturn(new User());

        List<PrivateMessageResponse> result = privateMessageService.listConversations(1L);

        assertEquals(1, result.size());
        assertEquals("最新消息", result.get(0).getContent());
    }

    @Test
    void markRead_success() {
        PrivateMessage msg = new PrivateMessage();
        msg.setId(1L);
        msg.setToUserId(1L);
        msg.setDeleted(0);

        when(privateMessageMapper.selectById(1L)).thenReturn(msg);
        when(privateMessageMapper.updateById(any(PrivateMessage.class))).thenReturn(1);

        assertDoesNotThrow(() -> privateMessageService.markRead(1L, 1L));
    }

    @Test
    void markRead_notReceiver_throws() {
        PrivateMessage msg = new PrivateMessage();
        msg.setId(1L);
        msg.setToUserId(2L);
        msg.setDeleted(0);

        when(privateMessageMapper.selectById(1L)).thenReturn(msg);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> privateMessageService.markRead(1L, 1L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void getUnreadCount_success() {
        when(privateMessageMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        Long count = privateMessageService.getUnreadCount(1L);

        assertEquals(5L, count);
    }
}
