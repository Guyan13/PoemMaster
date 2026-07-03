package com.poemaster.service.interaction.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.entity.interaction.Comment;
import com.poemaster.entity.interaction.Like;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.LikeMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.service.interaction.LikeService;
import com.poemaster.service.notification.NotificationEventService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeMapper likeMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PoetryCreationMapper poetryCreationMapper;
    private final NotificationEventService notificationEventService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long userId, String targetType, Long targetId) {
        Like exist = likeMapper.selectOne(
                new LambdaQueryWrapper<Like>()
                        .eq(Like::getUserId, userId)
                        .eq(Like::getTargetType, targetType)
                        .eq(Like::getTargetId, targetId));
        if (exist != null) {
            return; // 已点赞，幂等
        }

        Like like = new Like();
        like.setUserId(userId);
        like.setTargetType(targetType);
        like.setTargetId(targetId);
        likeMapper.insert(like);

        // 更新目标点赞数——使用数据库原子自增避免竞态
        if ("post".equals(targetType)) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, targetId)
                    .setSql("like_count = like_count + 1"));
        } else if ("comment".equals(targetType)) {
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, targetId)
                    .setSql("like_count = like_count + 1"));
        } else if ("poetry_creation".equals(targetType)) {
            poetryCreationMapper.update(null, new LambdaUpdateWrapper<PoetryCreation>()
                    .eq(PoetryCreation::getId, targetId)
                    .setSql("like_count = like_count + 1"));
        }

        notificationEventService.onLike(userId, targetType, targetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long userId, String targetType, Long targetId) {
        Like exist = likeMapper.selectOne(
                new LambdaQueryWrapper<Like>()
                        .eq(Like::getUserId, userId)
                        .eq(Like::getTargetType, targetType)
                        .eq(Like::getTargetId, targetId));
        if (exist == null) {
            return; // 未点赞，幂等
        }
        likeMapper.deleteById(exist.getId());

        // 更新目标点赞数——使用数据库原子自减避免竞态
        if ("post".equals(targetType)) {
            postMapper.update(null, new LambdaUpdateWrapper<Post>()
                    .eq(Post::getId, targetId)
                    .gt(Post::getLikeCount, 0)
                    .setSql("like_count = like_count - 1"));
        } else if ("comment".equals(targetType)) {
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, targetId)
                    .gt(Comment::getLikeCount, 0)
                    .setSql("like_count = like_count - 1"));
        } else if ("poetry_creation".equals(targetType)) {
            poetryCreationMapper.update(null, new LambdaUpdateWrapper<PoetryCreation>()
                    .eq(PoetryCreation::getId, targetId)
                    .gt(PoetryCreation::getLikeCount, 0)
                    .setSql("like_count = like_count - 1"));
        }
    }

    @Override
    public boolean hasLiked(Long userId, String targetType, Long targetId) {
        return likeMapper.selectOne(
                new LambdaQueryWrapper<Like>()
                        .eq(Like::getUserId, userId)
                        .eq(Like::getTargetType, targetType)
                        .eq(Like::getTargetId, targetId)) != null;
    }
}
