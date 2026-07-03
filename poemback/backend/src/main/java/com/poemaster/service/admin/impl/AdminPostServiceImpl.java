package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminPostDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.user.User;
import com.poemaster.enums.ContentStatus;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.admin.AdminPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理后台 — 内容审核服务实现。
 * 直接依赖 PostMapper + UserMapper，聚合用户信息返回。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminPostServiceImpl implements AdminPostService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;

    @Override
    public PageResult<AdminPostDTO> listPosts(int page, int size, String status) {
        Page<Post> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)
                .orderByDesc(Post::getCreatedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(Post::getStatus, status);
        }
        Page<Post> result = postMapper.selectPage(pageParam, wrapper);
        List<Long> userIds = result.getRecords().stream()
                .map(Post::getUserId)
                .distinct()
                .toList();
        Map<Long, User> userMap = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        List<AdminPostDTO> list = result.getRecords().stream()
                .map(p -> convertToDTO(p, userMap.get(p.getUserId())))
                .toList();
        return PageResult.of(list, result.getTotal(), page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewPost(Long postId, String action, String remark, Long reviewerId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted() != 0) {
            throw new BusinessException("帖子不存在");
        }
        String currentStatus = post.getStatus();
        if (!ContentStatus.SUBMITTED.getCode().equals(currentStatus)
                && !ContentStatus.RESUBMITTED.getCode().equals(currentStatus)) {
            throw new BusinessException("当前状态不允许审核");
        }
        if ("approve".equals(action)) {
            post.setStatus(ContentStatus.APPROVED.getCode());
            post.setReviewedBy(reviewerId);
            post.setReviewRemark(remark);
        } else if ("reject".equals(action)) {
            post.setStatus(ContentStatus.REJECTED.getCode());
            post.setReviewedBy(reviewerId);
            post.setReviewRemark(remark);
            post.setRejectedAt(LocalDateTime.now());
            post.setReviewCount((post.getReviewCount() != null ? post.getReviewCount() : 0) + 1);
            if (post.getOriginalContent() == null) {
                post.setOriginalContent(post.getContent());
            }
        } else {
            throw new BusinessException("审核操作无效");
        }
        postMapper.updateById(post);
        log.info("管理员审核帖子: postId={}, action={}, reviewerId={}", postId, action, reviewerId);
    }

    private AdminPostDTO convertToDTO(Post post, User user) {
        AdminPostDTO dto = new AdminPostDTO();
        dto.setId(post.getId());
        dto.setUserId(post.getUserId());
        dto.setUsername(user != null ? user.getUsername() : null);
        dto.setNickname(user != null ? user.getNickname() : null);
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setMediaUrls(post.getMediaUrls());
        dto.setStatus(post.getStatus());
        dto.setReviewCount(post.getReviewCount());
        dto.setRejectedAt(post.getRejectedAt());
        dto.setReviewRemark(post.getReviewRemark());
        dto.setCreatedAt(post.getCreatedAt());
        return dto;
    }
}
