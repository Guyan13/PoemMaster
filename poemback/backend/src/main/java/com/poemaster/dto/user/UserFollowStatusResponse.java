package com.poemaster.dto.user;

import lombok.Data;

/**
 * 用户关注状态响应体。
 */
@Data
public class UserFollowStatusResponse {

    private Long userId;
    private Boolean isFollowing;
}
