package com.poemaster.service.interaction;

public interface LikeService {

    void like(Long userId, String targetType, Long targetId);

    void unlike(Long userId, String targetType, Long targetId);

    boolean hasLiked(Long userId, String targetType, Long targetId);
}
