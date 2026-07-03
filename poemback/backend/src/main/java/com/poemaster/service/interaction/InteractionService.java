package com.poemaster.service.interaction;

import java.util.Map;

public interface InteractionService {

    Map<String, Object> getPosts(String type, Integer page, Integer size);

    Map<String, Object> likePost(String postId);

    Map<String, Object> unlikePost(String postId);

    Map<String, Object> sharePost(String postId);

    Map<String, Object> getNotifications(Integer page, Integer size);

    Integer getUnreadCount();

    Map<String, Object> searchPosts(String keyword);
}
