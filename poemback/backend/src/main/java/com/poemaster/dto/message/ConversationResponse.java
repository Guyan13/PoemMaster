package com.poemaster.dto.message;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * @author PoemasterTeam
 */
@Data
public class ConversationResponse {

    private Long peerUserId;
    private String peerNickname;
    private String lastContent;
    private LocalDateTime lastTime;
    private Long unreadCount;
}
