package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.PostRequest;
import com.poemaster.dto.interaction.PostResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.user.User;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.interaction.PostService;
import com.poemaster.service.review.ContentReviewService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private static final Set<String> VALID_POST_TYPES = Set.of("text", "audio", "image");

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final ContentReviewService contentReviewService;

    @Override
    public PageResult<PostResponse> listPosts(String sortBy, int page, int size) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)
                .eq(Post::getStatus, "approved");

        if ("hot".equals(sortBy)) {
            wrapper.orderByDesc(Post::getLikeCount, Post::getCommentCount);
        } else {
            wrapper.orderByDesc(Post::getCreatedAt);
        }

        Page<Post> resultPage = postMapper.selectPage(new Page<>(page, size), wrapper);
        List<Long> userIds = resultPage.getRecords().stream().map(Post::getUserId).distinct().toList();
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));
        List<PostResponse> list = resultPage.getRecords().stream()
                .map(p -> convertToResponse(p, userMap.get(p.getUserId())))
                .toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    public PostResponse getPostDetail(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted() == 1) {
            throw new BusinessException("帖子不存在");
        }
        // 增加浏览数——使用数据库原子自增避免竞态
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("view_count = view_count + 1"));
        post.setViewCount(post.getViewCount() + 1);
        return convertToResponse(post);
    }

    @Override
    public PostResponse createPost(Long userId, PostRequest request) {
        validatePostTypeMedia(request.getPostType(), request.getMediaUrls());

        Post post = new Post();
        post.setUserId(userId);
        post.setPostType(request.getPostType());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTags(request.getTags());
        post.setMediaUrls(request.getMediaUrls());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setStatus(ContentStatus.SUBMITTED.getCode());
        postMapper.insert(post);

        // 多媒体帖优先进入人工审核队列（暂不做AI识图/语音识别）
        String reviewContent = buildReviewContent(post);
        contentReviewService.submit(ContentType.POST, post.getId(), userId, reviewContent);
        return convertToResponse(post);
    }

    private String buildReviewContent(Post post) {
        if ("text".equals(post.getPostType())) {
            return post.getContent();
        }
        // 多媒体帖：将文字描述与媒体地址拼接送审，便于人工审核
        StringBuilder sb = new StringBuilder();
        if (post.getContent() != null && !post.getContent().isBlank()) {
            sb.append(post.getContent());
        }
        if (post.getMediaUrls() != null && !post.getMediaUrls().isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(" | ");
            }
            sb.append("媒体: ").append(post.getMediaUrls());
        }
        return sb.toString();
    }

    @Override
    public PostResponse updatePost(Long userId, Long postId, PostRequest request) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted() == 1) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权编辑");
        }

        validatePostTypeMedia(request.getPostType(), request.getMediaUrls());

        post.setPostType(request.getPostType());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTags(request.getTags());
        post.setMediaUrls(request.getMediaUrls());
        postMapper.updateById(post);

        return convertToResponse(post);
    }

    private void validatePostTypeMedia(String postType, String mediaUrls) {
        if (!VALID_POST_TYPES.contains(postType)) {
            throw new BusinessException(400, "帖子类型必须是 text、audio 或 image");
        }
        if ("text".equals(postType) && mediaUrls != null && !mediaUrls.isBlank()) {
            throw new BusinessException(400, "纯文本帖不支持上传媒体文件");
        }
        if (("audio".equals(postType) || "image".equals(postType))
                && (mediaUrls == null || mediaUrls.isBlank())) {
            throw new BusinessException(400, "音频/图片帖必须提供媒体文件地址");
        }
    }

    @Override
    public void deletePost(Long userId, Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted() == 1) {
            throw new BusinessException("帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除");
        }
        postMapper.deleteById(postId);
    }

    @Override
    public PageResult<PostResponse> getMyPosts(Long userId, int page, int size) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, userId)
                .eq(Post::getDeleted, 0)
                .orderByDesc(Post::getCreatedAt);
        Page<Post> resultPage = postMapper.selectPage(new Page<>(page, size), wrapper);
        List<Long> userIds = resultPage.getRecords().stream().map(Post::getUserId).distinct().toList();
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));
        List<PostResponse> list = resultPage.getRecords().stream()
                .map(p -> convertToResponse(p, userMap.get(p.getUserId())))
                .toList();
        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    private PostResponse convertToResponse(Post post) {
        PostResponse response = new PostResponse();
        BeanUtils.copyProperties(post, response);
        return response;
    }

    private PostResponse convertToResponse(Post post, User user) {
        PostResponse response = convertToResponse(post);
        if (user != null) {
            response.setNickname(user.getNickname());
            response.setAvatarUrl(user.getAvatarUrl());
        }
        return response;
    }
}
