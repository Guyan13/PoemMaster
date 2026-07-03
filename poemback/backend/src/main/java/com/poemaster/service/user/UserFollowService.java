package com.poemaster.service.user;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.user.FollowResponse;

/**
 * 用户关注服务接口。
 */
public interface UserFollowService {

    void follow(Long followerId, Long followingId);

    void unfollow(Long followerId, Long followingId);

    PageResult<FollowResponse> listFollowers(Long userId, int page, int size);

    PageResult<FollowResponse> listFollowing(Long userId, int page, int size);

    boolean isFollowing(Long followerId, Long followingId);
}
