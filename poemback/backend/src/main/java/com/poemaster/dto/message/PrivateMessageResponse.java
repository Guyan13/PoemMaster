package com.poemaster.dto.message;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PrivateMessageResponse {

    private Long id;
    private Long fromUserId;
    private String fromNickname;
    private String fromAvatarUrl;
    private Long toUserId;
    private String content;
    private String contentType;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
