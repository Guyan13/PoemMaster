package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.interaction.RepostRequest;
import com.poemaster.dto.interaction.RepostResponse;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.interaction.PostRepost;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.interaction.PostRepostMapper;
import com.poemaster.service.interaction.RepostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RepostServiceImpl implements RepostService {

    private final PostRepostMapper postRepostMapper;
    private final PostMapper postMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RepostResponse repost(Long userId, RepostRequest request) {
        Long originalPostId = request.getOriginalPostId();
        Post post = postMapper.selectById(originalPostId);
        if (post == null || post.getDeleted() == 1) {
            throw new BusinessException(404, "原帖不存在");
        }
        if (!"approved".equals(post.getStatus())) {
            throw new BusinessException(403, "该帖子暂不支持转发");
        }

        PostRepost repost = new PostRepost();
        repost.setOriginalPostId(originalPostId);
        repost.setUserId(userId);
        repost.setComment(request.getComment());
        postRepostMapper.insert(repost);

        // 原子自增转发数
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, originalPostId)
                .setSql("shares = shares + 1"));

        return convertToResponse(repost);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRepost(Long userId, Long repostId) {
        PostRepost repost = postRepostMapper.selectById(repostId);
        if (repost == null || repost.getDeleted() == 1) {
            throw new BusinessException(404, "转发记录不存在");
        }
        if (!repost.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除");
        }
        postRepostMapper.deleteById(repostId);

        // 原子自减转发数
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, repost.getOriginalPostId())
                .setSql("shares = shares - 1"));
    }

    @Override
    public PageResult<RepostResponse> listRepostsByPost(Long postId, int page, int size) {
        LambdaQueryWrapper<PostRepost> wrapper = new LambdaQueryWrapper<PostRepost>()
                .eq(PostRepost::getOriginalPostId, postId)
                .orderByDesc(PostRepost::getCreatedAt);

        Page<PostRepost> resultPage = postRepostMapper.selectPage(new Page<>(page, size), wrapper);
        List<RepostResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    public PageResult<RepostResponse> listMyReposts(Long userId, int page, int size) {
        LambdaQueryWrapper<PostRepost> wrapper = new LambdaQueryWrapper<PostRepost>()
                .eq(PostRepost::getUserId, userId)
                .orderByDesc(PostRepost::getCreatedAt);

        Page<PostRepost> resultPage = postRepostMapper.selectPage(new Page<>(page, size), wrapper);
        List<RepostResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    private RepostResponse convertToResponse(PostRepost repost) {
        RepostResponse response = new RepostResponse();
        BeanUtils.copyProperties(repost, response);
        return response;
    }
}
