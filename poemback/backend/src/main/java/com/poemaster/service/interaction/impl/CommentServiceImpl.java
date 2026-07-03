package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.CommentRequest;
import com.poemaster.dto.interaction.CommentResponse;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.interaction.CommentService;
import com.poemaster.service.notification.NotificationEventService;
import com.poemaster.service.review.ContentReviewService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final PoetryCreationMapper poetryCreationMapper;
    private final ContentReviewService contentReviewService;
    private final NotificationEventService notificationEventService;

    @Override
    public PageResult<CommentResponse> listComments(Long postId, int page, int size) {
        return listComments("post", postId, page, size);
    }

    @Override
    public PageResult<CommentResponse> listComments(String targetType, Long targetId, int page, int size) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, targetType)
                .eq(Comment::getPostId, targetId)
                .eq(Comment::getDeleted, 0)
                .eq(Comment::getStatus, ContentStatus.APPROVED.getCode())
                .orderByDesc(Comment::getCreatedAt);

        Page<Comment> resultPage = commentMapper.selectPage(new Page<>(page, size), wrapper);
        List<CommentResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentResponse addComment(Long userId, Long postId, CommentRequest request) {
        return addComment(userId, postId, "post", request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentResponse addComment(Long userId, Long targetId, String targetType, CommentRequest request) {
        validateTarget(targetType, targetId);

        Comment comment = new Comment();
        comment.setPostId(targetId);
        comment.setTargetType(targetType);
        comment.setUserId(userId);
        comment.setContent(request.getContent());
        comment.setParentId(0L);
        comment.setLikeCount(0);
        comment.setStatus(ContentStatus.SUBMITTED.getCode());
        commentMapper.insert(comment);

        contentReviewService.submit(ContentType.COMMENT, comment.getId(), userId, comment.getContent());

        // 更新目标评论数——使用数据库原子自增避免竞态
        incrementCommentCount(targetType, targetId);

        if ("post".equals(targetType)) {
            notificationEventService.onComment(comment.getId(), targetId, userId);
        }

        return convertToResponse(comment);
    }

    private void validateTarget(String targetType, Long targetId) {
        if ("post".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            if (post == null || post.getDeleted() == 1) {
                throw new BusinessException("帖子不存在");
            }
        } else if ("poetry_creation".equals(targetType)) {
            PoetryCreation creation = poetryCreationMapper.selectById(targetId);
            if (creation == null || creation.getDeleted() == 1) {
                throw new BusinessException("创作不存在");
            }
        } else {
            throw new BusinessException(400, "不支持的目标类型");
        }
    }

    private void incrementCommentCount(String targetType, Long targetId) {
        if ("post".equals(targetType)) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, targetId)
                    .setSql("comment_count = comment_count + 1"));
        } else if ("poetry_creation".equals(targetType)) {
            poetryCreationMapper.update(null, new LambdaUpdateWrapper<PoetryCreation>()
                    .eq(PoetryCreation::getId, targetId)
                    .setSql("comment_count = comment_count + 1"));
        }
    }

    private CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        BeanUtils.copyProperties(comment, response);
        return response;
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getDeleted() == 1) {
            throw new BusinessException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除他人评论");
        }
        commentMapper.deleteById(commentId);
    }
}
