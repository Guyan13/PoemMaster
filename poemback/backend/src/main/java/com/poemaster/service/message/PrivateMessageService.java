package com.poemaster.service.message;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.message.PrivateMessageResponse;

import java.util.List;

/**
 * @author PoemasterTeam
 */
public interface PrivateMessageService {

    /**
     * 发送私信。
     * @param fromUserId ID
     * @param toUserId ID
     * @param content 内容
     * @return 结果
     */
    PrivateMessageResponse sendMessage(Long fromUserId, Long toUserId, String content);

    /**
     * 获取与某用户的会话消息列表（分页）。
     * @param userId ID
     * @param peerUserId ID
     * @param page page
     * @param size size
     * @return 分页结果
     */
    IPage<PrivateMessageResponse> getConversation(Long userId, Long peerUserId, long page, long size);

    /**
     * 获取会话列表（每个会话最后一条消息）。
     * @param userId ID
     * @return 列表
     */
    List<PrivateMessageResponse> listConversations(Long userId);

    /**
     * 标记消息已读。
     * @param userId ID
     * @param messageId ID
     */
    void markRead(Long userId, Long messageId);

    /**
     * 获取未读消息数量。
     * @param userId ID
     * @return 结果
     */
    Long getUnreadCount(Long userId);

    /**
     * 删除与某用户的所有私信会话。
     * @param userId 当前用户ID
     * @param peerUserId 对方用户ID
     */
    void deleteConversation(Long userId, Long peerUserId);
}
