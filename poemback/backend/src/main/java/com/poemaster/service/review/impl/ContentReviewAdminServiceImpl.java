package com.poemaster.service.review.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.review.ContentReviewAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * UGC审核管理端查询服务实现。
 */
@Service
@RequiredArgsConstructor
public class ContentReviewAdminServiceImpl implements ContentReviewAdminService {

    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PoetryCreationMapper poetryCreationMapper;

    @Override
    public List<Map<String, Object>> listPendingMachineReviews(ContentType contentType, int page, int size) {
        return listByStatus(contentType, ContentStatus.SUBMITTED, page, size);
    }

    @Override
    public List<Map<String, Object>> listPendingManualReviews(ContentType contentType, int page, int size) {
        return listByStatus(contentType, ContentStatus.RESUBMITTED, page, size);
    }

    private List<Map<String, Object>> listByStatus(ContentType contentType,
                                                    ContentStatus status, int page, int size) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (contentType == null || contentType == ContentType.POST) {
            result.addAll(queryPosts(status, page, size));
        }
        if (contentType == null || contentType == ContentType.COMMENT) {
            result.addAll(queryComments(status, page, size));
        }
        if (contentType == null || contentType == ContentType.POETRY_CREATION) {
            result.addAll(queryCreations(status, page, size));
        }
        return result;
    }

    private List<Map<String, Object>> queryPosts(ContentStatus status, int page, int size) {
        Page<Post> postPage = postMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getDeleted, 0)
                        .eq(Post::getStatus, status.getCode())
                        .orderByDesc(Post::getCreatedAt));
        return postPage.getRecords().stream()
                .map(post -> buildPostMap(post, status)).toList();
    }

    private Map<String, Object> buildPostMap(Post post, ContentStatus status) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("type", ContentType.POST.getCode());
        map.put("id", post.getId());
        map.put("userId", post.getUserId());
        map.put("title", post.getTitle() == null ? "" : post.getTitle());
        map.put("content", post.getContent() == null ? "" : post.getContent());
        map.put("status", post.getStatus());
        map.put("createdAt", post.getCreatedAt());
        if (status == ContentStatus.RESUBMITTED) {
            map.put("reviewCount", post.getReviewCount() == null ? 0 : post.getReviewCount());
        }
        return map;
    }

    private List<Map<String, Object>> queryComments(ContentStatus status, int page, int size) {
        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getDeleted, 0)
                        .eq(Comment::getStatus, status.getCode())
                        .orderByDesc(Comment::getCreatedAt));
        return commentPage.getRecords().stream()
                .map(comment -> buildCommentMap(comment, status)).toList();
    }

    private Map<String, Object> buildCommentMap(Comment comment, ContentStatus status) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("type", ContentType.COMMENT.getCode());
        map.put("id", comment.getId());
        map.put("userId", comment.getUserId());
        map.put("postId", comment.getPostId());
        map.put("content", comment.getContent() == null ? "" : comment.getContent());
        map.put("status", comment.getStatus());
        map.put("createdAt", comment.getCreatedAt());
        if (status == ContentStatus.RESUBMITTED) {
            map.put("reviewCount", comment.getReviewCount() == null ? 0 : comment.getReviewCount());
        }
        return map;
    }

    private List<Map<String, Object>> queryCreations(ContentStatus status, int page, int size) {
        Page<PoetryCreation> creationPage = poetryCreationMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getDeleted, 0)
                        .eq(PoetryCreation::getStatus, status.getCode())
                        .orderByDesc(PoetryCreation::getCreatedAt));
        return creationPage.getRecords().stream()
                .map(creation -> buildCreationMap(creation, status)).toList();
    }

    private Map<String, Object> buildCreationMap(PoetryCreation creation, ContentStatus status) {
        Map<String, Object> map = new java.util.HashMap<>();
        map.put("type", ContentType.POETRY_CREATION.getCode());
        map.put("id", creation.getId());
        map.put("userId", creation.getUserId());
        map.put("theme", creation.getTheme() == null ? "" : creation.getTheme());
        map.put("content", creation.getContent() == null ? "" : creation.getContent());
        map.put("status", creation.getStatus());
        map.put("createdAt", creation.getCreatedAt());
        if (status == ContentStatus.RESUBMITTED) {
            map.put("reviewCount", creation.getReviewCount() == null ? 0 : creation.getReviewCount());
        }
        return map;
    }
}
