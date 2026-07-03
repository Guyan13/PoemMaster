package com.poemaster.service.review.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.entity.review.ContentReviewLog;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.mapper.review.ContentReviewLogMapper;
import com.poemaster.service.review.ContentReviewService;
import com.poemaster.service.review.SaveLogParam;
import com.poemaster.service.review.TransitionParam;
import com.poemaster.util.TextSimilarityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.function.Supplier;

/**
 * UGC内容审核服务实现。
 *
 * <p>状态机：
 * submitted → reviewing → approved
 *              ↓
 *           rejected → editing → resubmitted → reviewing → approved/rejected/locked
 */
@Service
@RequiredArgsConstructor
public class ContentReviewServiceImpl implements ContentReviewService {

    private static final int MAX_RESUBMIT_COUNT = 2;
    private static final int RESUBMIT_HOURS_LIMIT = 72;
    private static final double MIN_DIFFERENCE_PERCENT = 30.0;

    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PoetryCreationMapper poetryCreationMapper;
    private final ContentReviewLogMapper reviewLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(ContentType contentType, Long targetId, Long userId, String content) {
        ContentStatus to = ContentStatus.SUBMITTED;
        updateStatus(contentType, targetId,
                () -> buildSubmitWrapper(Post.class, targetId, to, content),
                () -> buildSubmitWrapper(Comment.class, targetId, to, content),
                () -> buildSubmitWrapper(PoetryCreation.class, targetId, to, content));
        saveLog(new SaveLogParam(contentType, targetId, "submit", null, to, 0L, null, null));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void machineApprove(ContentType contentType, Long targetId) {
        transition(contentType, targetId,
                new TransitionParam(ContentStatus.SUBMITTED, ContentStatus.APPROVED,
                        0L, null, "machine_approve"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void machineReject(ContentType contentType, Long targetId, String remark) {
        transition(contentType, targetId,
                new TransitionParam(ContentStatus.SUBMITTED, ContentStatus.REJECTED,
                        0L, remark, "machine_reject"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resubmit(ContentType contentType, Long targetId, Long userId, String newContent) {
        Object entity = fetchEntity(contentType, targetId);
        String status = extractStatus(entity);
        if (!ContentStatus.REJECTED.getCode().equals(status)) {
            throw new BusinessException("仅被驳回的内容可修改重提");
        }

        LocalDateTime rejectedAt = extractRejectedAt(entity);
        if (rejectedAt != null
                && ChronoUnit.HOURS.between(rejectedAt, LocalDateTime.now()) > RESUBMIT_HOURS_LIMIT) {
            lockContent(contentType, targetId);
            throw new BusinessException("已超过" + RESUBMIT_HOURS_LIMIT + "小时修改期限，内容已被永久锁定");
        }

        Integer reviewCount = extractReviewCount(entity);
        if (reviewCount != null && reviewCount >= MAX_RESUBMIT_COUNT) {
            lockContent(contentType, targetId);
            throw new BusinessException("已达最大重提次数，内容已被永久锁定");
        }

        String originalContent = extractOriginalContent(entity);
        double similarity = TextSimilarityUtil.calculateSimilarity(originalContent, newContent);
        if (similarity > (100.0 - MIN_DIFFERENCE_PERCENT)) {
            throw new BusinessException("重提内容与原文相似度过高（需差异>"
                    + MIN_DIFFERENCE_PERCENT + "%），请修改后重试");
        }

        ContentStatus to = ContentStatus.RESUBMITTED;
        updateStatus(contentType, targetId,
                () -> buildResubmitWrapper(Post.class, targetId, to, newContent, reviewCount),
                () -> buildResubmitWrapper(Comment.class, targetId, to, newContent, reviewCount),
                () -> buildResubmitWrapper(PoetryCreation.class, targetId, to, newContent, reviewCount));
        saveLog(new SaveLogParam(contentType, targetId, "resubmit",
                ContentStatus.REJECTED, to, userId, null, BigDecimal.valueOf(similarity)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualApprove(ContentType contentType, Long targetId, Long reviewerId, String remark) {
        transition(contentType, targetId,
                new TransitionParam(ContentStatus.RESUBMITTED, ContentStatus.APPROVED,
                        reviewerId, remark, "manual_approve"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualReject(ContentType contentType, Long targetId, Long reviewerId, String remark) {
        Object entity = fetchEntity(contentType, targetId);
        Integer reviewCount = extractReviewCount(entity);
        if (reviewCount != null && reviewCount >= MAX_RESUBMIT_COUNT) {
            lockContent(contentType, targetId);
            saveLog(new SaveLogParam(contentType, targetId, "lock",
                    ContentStatus.REJECTED, ContentStatus.LOCKED, reviewerId,
                    "第" + (reviewCount + 1) + "次驳回，永久锁定", null));
            throw new BusinessException("第" + (reviewCount + 1) + "次驳回，内容已永久锁定");
        }
        transition(contentType, targetId,
                new TransitionParam(ContentStatus.RESUBMITTED, ContentStatus.REJECTED,
                        reviewerId, remark, "manual_reject"));
    }

    private void transition(ContentType contentType, Long targetId, TransitionParam param) {
        Object entity = fetchEntity(contentType, targetId);
        String currentStatus = extractStatus(entity);
        if (!param.getExpectedFrom().getCode().equals(currentStatus)) {
            throw new BusinessException("当前状态不允许此操作：" + currentStatus);
        }
        updateStatus(contentType, targetId,
                () -> buildTransitionWrapper(Post.class, targetId, param),
                () -> buildTransitionWrapper(Comment.class, targetId, param),
                () -> buildTransitionWrapper(PoetryCreation.class, targetId, param));
        saveLog(new SaveLogParam(contentType, targetId, param.getAction(),
                param.getExpectedFrom(), param.getTo(), param.getReviewerId(),
                param.getRemark(), null));
    }

    @SuppressWarnings("unchecked")
    private static <T> UpdateWrapper<T> buildSubmitWrapper(
            Class<T> clazz, Long targetId, ContentStatus to, String content) {
        if (clazz == Post.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Post>()
                    .eq("id", targetId)
                    .set("status", to.getCode())
                    .set("review_count", 0)
                    .set("rejected_at", null)
                    .set("reviewed_by", null)
                    .set("review_remark", null)
                    .set("original_content", content);
        }
        if (clazz == Comment.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Comment>()
                    .eq("id", targetId)
                    .set("status", to.getCode())
                    .set("review_count", 0)
                    .set("rejected_at", null)
                    .set("reviewed_by", null)
                    .set("review_remark", null)
                    .set("original_content", content);
        }
        return (UpdateWrapper<T>) new UpdateWrapper<PoetryCreation>()
                .eq("id", targetId)
                .set("status", to.getCode())
                .set("review_count", 0)
                .set("rejected_at", null)
                .set("reviewed_by", null)
                .set("review_remark", null)
                .set("original_content", content);
    }

    @SuppressWarnings("unchecked")
    private static <T> UpdateWrapper<T> buildResubmitWrapper(
            Class<T> clazz, Long targetId, ContentStatus to, String newContent, Integer reviewCount) {
        int nextCount = (reviewCount == null ? 0 : reviewCount) + 1;
        if (clazz == Post.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Post>()
                    .eq("id", targetId)
                    .set("status", to.getCode())
                    .set("content", newContent)
                    .set("review_count", nextCount);
        }
        if (clazz == Comment.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Comment>()
                    .eq("id", targetId)
                    .set("status", to.getCode())
                    .set("content", newContent)
                    .set("review_count", nextCount);
        }
        return (UpdateWrapper<T>) new UpdateWrapper<PoetryCreation>()
                .eq("id", targetId)
                .set("status", to.getCode())
                .set("content", newContent)
                .set("review_count", nextCount);
    }

    @SuppressWarnings("unchecked")
    private static <T> UpdateWrapper<T> buildTransitionWrapper(
            Class<T> clazz, Long targetId, TransitionParam param) {
        if (clazz == Post.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Post>()
                    .eq("id", targetId)
                    .set("status", param.getTo().getCode())
                    .set("reviewed_by", param.getReviewerId())
                    .set("review_remark", param.getRemark())
                    .set("rejected_at",
                            param.getTo() == ContentStatus.REJECTED
                                    ? LocalDateTime.now() : null);
        }
        if (clazz == Comment.class) {
            return (UpdateWrapper<T>) new UpdateWrapper<Comment>()
                    .eq("id", targetId)
                    .set("status", param.getTo().getCode())
                    .set("reviewed_by", param.getReviewerId())
                    .set("review_remark", param.getRemark())
                    .set("rejected_at",
                            param.getTo() == ContentStatus.REJECTED
                                    ? LocalDateTime.now() : null);
        }
        return (UpdateWrapper<T>) new UpdateWrapper<PoetryCreation>()
                .eq("id", targetId)
                .set("status", param.getTo().getCode())
                .set("reviewed_by", param.getReviewerId())
                .set("review_remark", param.getRemark())
                .set("rejected_at",
                        param.getTo() == ContentStatus.REJECTED
                                ? LocalDateTime.now() : null);
    }

    private void lockContent(ContentType contentType, Long targetId) {
        updateStatus(contentType, targetId,
                () -> new UpdateWrapper<Post>()
                        .eq("id", targetId)
                        .set("status", ContentStatus.LOCKED.getCode()),
                () -> new UpdateWrapper<Comment>()
                        .eq("id", targetId)
                        .set("status", ContentStatus.LOCKED.getCode()),
                () -> new UpdateWrapper<PoetryCreation>()
                        .eq("id", targetId)
                        .set("status", ContentStatus.LOCKED.getCode()));
    }

    @SuppressWarnings("unchecked")
    private void updateStatus(ContentType contentType, Long targetId,
                              Supplier<?> postWrapper,
                              Supplier<?> commentWrapper,
                              Supplier<?> creationWrapper) {
        int rows;
        switch (contentType) {
            case POST:
                rows = postMapper.update(null,
                        (UpdateWrapper<Post>) postWrapper.get());
                break;
            case COMMENT:
                rows = commentMapper.update(null,
                        (UpdateWrapper<Comment>) commentWrapper.get());
                break;
            case POETRY_CREATION:
                rows = poetryCreationMapper.update(null,
                        (UpdateWrapper<PoetryCreation>) creationWrapper.get());
                break;
            default:
                throw new BusinessException("不支持的内容类型");
        }
        if (rows == 0) {
            throw new BusinessException("内容不存在或状态已变更");
        }
    }

    private Object fetchEntity(ContentType contentType, Long targetId) {
        return switch (contentType) {
            case POST -> postMapper.selectById(targetId);
            case COMMENT -> commentMapper.selectById(targetId);
            case POETRY_CREATION -> poetryCreationMapper.selectById(targetId);
        };
    }

    private String extractStatus(Object entity) {
        if (entity instanceof Post post) {
            return post.getStatus();
        }
        if (entity instanceof Comment comment) {
            return comment.getStatus();
        }
        if (entity instanceof PoetryCreation creation) {
            return creation.getStatus();
        }
        return null;
    }

    private LocalDateTime extractRejectedAt(Object entity) {
        if (entity instanceof Post post) {
            return post.getRejectedAt();
        }
        if (entity instanceof Comment comment) {
            return comment.getRejectedAt();
        }
        if (entity instanceof PoetryCreation creation) {
            return creation.getRejectedAt();
        }
        return null;
    }

    private Integer extractReviewCount(Object entity) {
        if (entity instanceof Post post) {
            return post.getReviewCount();
        }
        if (entity instanceof Comment comment) {
            return comment.getReviewCount();
        }
        if (entity instanceof PoetryCreation creation) {
            return creation.getReviewCount();
        }
        return null;
    }

    private String extractOriginalContent(Object entity) {
        if (entity instanceof Post post) {
            return post.getOriginalContent();
        }
        if (entity instanceof Comment comment) {
            return comment.getOriginalContent();
        }
        if (entity instanceof PoetryCreation creation) {
            return creation.getOriginalContent();
        }
        return null;
    }

    private void saveLog(SaveLogParam param) {
        ContentReviewLog log = new ContentReviewLog();
        log.setTargetType(param.getContentType().getCode());
        log.setTargetId(param.getTargetId());
        log.setAction(param.getAction());
        log.setFromStatus(param.getFrom() == null ? null : param.getFrom().getCode());
        log.setToStatus(param.getTo() == null ? null : param.getTo().getCode());
        log.setReviewerId(param.getReviewerId());
        log.setRemark(param.getRemark());
        log.setSimilarity(param.getSimilarity());
        reviewLogMapper.insert(log);
    }
}
