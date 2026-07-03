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
import com.poemaster.service.message.PrivateMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

/**
 * @author PoemasterTeam
 */
@Service
@RequiredArgsConstructor
public class PrivateMessageServiceImpl implements PrivateMessageService {

    private final PrivateMessageMapper privateMessageMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrivateMessageResponse sendMessage(Long fromUserId, Long toUserId, String content) {
        if (fromUserId.equals(toUserId)) {
            throw new BusinessException("不能给自己发送私信");
        }
        PrivateMessage message = new PrivateMessage();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content);
        message.setContentType("text");
        message.setIsRead(false);
        privateMessageMapper.insert(message);
        return convert(message);
    }

    @Override
    public IPage<PrivateMessageResponse> getConversation(Long userId, Long peerUserId, long page, long size) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getDeleted, 0)
                .and(w -> w
                        .eq(PrivateMessage::getFromUserId, userId)
                        .eq(PrivateMessage::getToUserId, peerUserId)
                        .or()
                        .eq(PrivateMessage::getFromUserId, peerUserId)
                        .eq(PrivateMessage::getToUserId, userId))
                .orderByDesc(PrivateMessage::getCreatedAt);
        return privateMessageMapper.selectPage(new Page<>(page, size), wrapper).convert(this::convert);
    }

    @Override
    public List<PrivateMessageResponse> listConversations(Long userId) {
        List<PrivateMessage> all = privateMessageMapper.selectList(
                new LambdaQueryWrapper<PrivateMessage>()
                        .eq(PrivateMessage::getDeleted, 0)
                        .and(w -> w.eq(PrivateMessage::getFromUserId, userId)
                                .or()
                                .eq(PrivateMessage::getToUserId, userId))
                        .orderByDesc(PrivateMessage::getCreatedAt));

        LinkedHashMap<Long, PrivateMessageResponse> map = new LinkedHashMap<>();
        for (PrivateMessage msg : all) {
            Long peerId = Objects.equals(msg.getFromUserId(), userId) ? msg.getToUserId() : msg.getFromUserId();
            map.putIfAbsent(peerId, convert(msg));
        }
        return List.copyOf(map.values());
    }

    @Override
    public void markRead(Long userId, Long messageId) {
        PrivateMessage message = privateMessageMapper.selectById(messageId);
        if (message == null || Objects.equals(message.getDeleted(), 1)) {
            throw new BusinessException("消息不存在");
        }
        if (!message.getToUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        PrivateMessage update = new PrivateMessage();
        update.setId(messageId);
        update.setIsRead(true);
        privateMessageMapper.updateById(update);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return privateMessageMapper.selectCount(
                new LambdaQueryWrapper<PrivateMessage>()
                        .eq(PrivateMessage::getDeleted, 0)
                        .eq(PrivateMessage::getToUserId, userId)
                        .eq(PrivateMessage::getIsRead, false));
    }

    private PrivateMessageResponse convert(PrivateMessage msg) {
        PrivateMessageResponse r = new PrivateMessageResponse();
        r.setId(msg.getId());
        r.setFromUserId(msg.getFromUserId());
        r.setToUserId(msg.getToUserId());
        r.setContent(msg.getContent());
        r.setContentType(msg.getContentType());
        r.setIsRead(msg.getIsRead());
        r.setCreatedAt(msg.getCreatedAt());

        User user = userMapper.selectById(msg.getFromUserId());
        if (user != null) {
            r.setFromNickname(user.getNickname());
            r.setFromAvatarUrl(user.getAvatarUrl());
        }
        return r;
    }

    @Override
    public void deleteConversation(Long userId, Long peerUserId) {
        LambdaQueryWrapper<PrivateMessage> wrapper = new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getDeleted, 0)
                .and(w -> w.eq(PrivateMessage::getFromUserId, userId)
                        .eq(PrivateMessage::getToUserId, peerUserId)
                        .or()
                        .eq(PrivateMessage::getFromUserId, peerUserId)
                        .eq(PrivateMessage::getToUserId, userId));
        privateMessageMapper.delete(wrapper);
    }
}
