package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 关注/粉丝列表响应体。
 */
@Data
public class FollowResponse {

    private Long userId;
    private String nickname;
    private String avatarUrl;
    private Integer level;
    private LocalDateTime followedAt;
}
