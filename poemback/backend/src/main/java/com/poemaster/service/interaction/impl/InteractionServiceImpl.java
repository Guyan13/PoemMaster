package com.poemaster.service.interaction.impl;

import com.poemaster.service.interaction.InteractionService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class InteractionServiceImpl implements InteractionService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Map<String, Object>> posts = new CopyOnWriteArrayList<>(List.of(
        post("post-1", "墨雨听风", "小满节气品读", "今日小满，读欧阳修《小满》有感：夜莺啼绿柳，皓月醒长空。", "text", "感悟分享", List.of("节气", "宋词"), 328, 45, 12, "approved", "2026-05-20T08:00:00Z"),
        post("post-2", "诗词小达人", "毛笔插图", "分享一幅我画的杜甫诗意插图", "image", "毛笔插画", List.of("杜甫", "插画"), 215, 32, 8, "approved", "2026-05-19T15:30:00Z"),
        post("post-3", "长安月影", "朗诵《春江花月夜》", "春江潮水连海平，海上明月共潮生...", "audio", "朗诵音频", List.of("朗诵", "唐诗"), 486, 67, 28, "approved", "2026-05-19T10:00:00Z")
    ));

    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>(List.of(
        notification("notif-1", "like", "墨雨听风 赞了你的帖子", false, "2026-05-20T09:00:00Z"),
        notification("notif-2", "comment", "长安月影 评论了你的帖子", false, "2026-05-20T08:30:00Z"),
        notification("notif-3", "follow", "松风照月 关注了你", true, "2026-05-19T18:00:00Z"),
        notification("notif-4", "system", "2026诗词大会海选赛报名倒计时3天", false, "2026-05-18T12:00:00Z")
    ));

    @Override
    public Map<String, Object> getPosts(String type, Integer page, Integer size) {
        Map<String, Object> livePost = post(
            "live-" + System.currentTimeMillis(),
            "Spring实时接口",
            "接口实时动态 " + LocalTime.now().format(TIME_FORMATTER),
            "这条内容由 Spring Boot 在请求时生成，用于确认前端已切到 Java 后端。",
            "text",
            "感悟分享",
            List.of("Spring", "实时刷新"),
            100 + (int) (System.currentTimeMillis() % 80),
            20,
            6,
            "approved",
            Instant.now().toString()
        );

        List<Map<String, Object>> list = new ArrayList<>();
        list.add(livePost);
        list.addAll(posts);
        if (type != null && !type.isBlank() && !"hot".equals(type)) {
            list = list.stream().filter(item -> type.equals(item.get("category"))).toList();
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        data.put("page", page);
        data.put("size", size);
        return data;
    }

    @Override
    public Map<String, Object> likePost(String postId) {
        Map<String, Object> post = findPost(postId);
        if (post != null) {
            post.put("likes", Integer.parseInt(String.valueOf(post.get("likes"))) + 1);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("liked", true);
        data.put("likes", post == null ? 0 : post.get("likes"));
        return data;
    }

    @Override
    public Map<String, Object> unlikePost(String postId) {
        Map<String, Object> post = findPost(postId);
        if (post != null) {
            int likes = Integer.parseInt(String.valueOf(post.get("likes")));
            post.put("likes", Math.max(0, likes - 1));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("liked", false);
        data.put("likes", post == null ? 0 : post.get("likes"));
        return data;
    }

    @Override
    public Map<String, Object> sharePost(String postId) {
        Map<String, Object> post = findPost(postId);
        if (post != null) {
            post.put("shares", Integer.parseInt(String.valueOf(post.get("shares"))) + 1);
        }
        return Map.of("shared", true);
    }

    @Override
    public Map<String, Object> getNotifications(Integer page, Integer size) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", notifications);
        data.put("total", notifications.size());
        data.put("unreadCount", getUnreadCount());
        data.put("page", page);
        data.put("size", size);
        return data;
    }

    @Override
    public Integer getUnreadCount() {
        return (int) notifications.stream().filter(item -> !Boolean.parseBoolean(String.valueOf(item.get("isRead")))).count();
    }

    private Map<String, Object> findPost(String postId) {
        return posts.stream().filter(item -> postId.equals(item.get("id"))).findFirst().orElse(null);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static Map<String, Object> post(String id, String nickname, String title, String content, String type,
                                             String category, List<String> tags, int likes, int comments, int shares,
                                             String status, String createdAt) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("userId", id + "-user");
        item.put("nickname", nickname);
        item.put("avatarUrl", "");
        item.put("title", title);
        item.put("content", content);
        item.put("type", type);
        item.put("category", category);
        item.put("tags", tags);
        item.put("likes", likes);
        item.put("comments", comments);
        item.put("shares", shares);
        item.put("status", status);
        item.put("createdAt", createdAt);
        return item;
    }

    private static Map<String, Object> notification(String id, String type, String content, boolean isRead, String createdAt) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", id);
        item.put("type", type);
        item.put("content", content);
        item.put("isRead", isRead);
        item.put("createdAt", createdAt);
        return item;
    }

    @Override
    public Map<String, Object> searchPosts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Map.of("list", List.of(), "total", 0);
        }
        List<Map<String, Object>> matched = posts.stream()
                .filter(p -> {
                    String title = String.valueOf(p.getOrDefault("title", ""));
                    String content = String.valueOf(p.getOrDefault("content", ""));
                    return title.contains(keyword) || content.contains(keyword);
                })
                .toList();
        return Map.of("list", matched, "total", matched.size());
    }
}
