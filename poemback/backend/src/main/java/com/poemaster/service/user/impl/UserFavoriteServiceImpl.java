package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.user.FavoriteRequest;
import com.poemaster.dto.user.FavoriteResponse;
import com.poemaster.entity.user.UserFavorite;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserFavoriteMapper;
import com.poemaster.service.user.UserFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户收藏服务实现。
 */
@Service
@RequiredArgsConstructor
public class UserFavoriteServiceImpl implements UserFavoriteService {

    private final UserFavoriteMapper userFavoriteMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteResponse addFavorite(Long userId, FavoriteRequest request) {
        UserFavorite exist = userFavoriteMapper.selectOne(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getTargetType, request.getTargetType())
                        .eq(UserFavorite::getTargetId, request.getTargetId()));
        if (exist != null) {
            throw new BusinessException(409, "已收藏该内容");
        }

        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setTargetType(request.getTargetType());
        favorite.setTargetId(request.getTargetId());
        userFavoriteMapper.insert(favorite);

        return convertToResponse(favorite);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long userId, Long favoriteId) {
        UserFavorite favorite = userFavoriteMapper.selectById(favoriteId);
        if (favorite == null) {
            throw new BusinessException(404, "收藏记录不存在");
        }
        if (!favorite.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        userFavoriteMapper.deleteById(favoriteId);
    }

    @Override
    public PageResult<FavoriteResponse> listMyFavorites(Long userId, String targetType, int page, int size) {
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreatedAt);

        if (targetType != null && !targetType.isBlank()) {
            wrapper.eq(UserFavorite::getTargetType, targetType);
        }

        Page<UserFavorite> resultPage = userFavoriteMapper.selectPage(new Page<>(page, size), wrapper);
        List<FavoriteResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();

        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    private FavoriteResponse convertToResponse(UserFavorite favorite) {
        FavoriteResponse response = new FavoriteResponse();
        BeanUtils.copyProperties(favorite, response);
        return response;
    }
}
