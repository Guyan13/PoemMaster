package com.poemaster.service.user;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.user.FavoriteRequest;
import com.poemaster.dto.user.FavoriteResponse;

/**
 * 用户收藏服务接口。
 */
public interface UserFavoriteService {

    FavoriteResponse addFavorite(Long userId, FavoriteRequest request);

    void removeFavorite(Long userId, Long favoriteId);

    PageResult<FavoriteResponse> listMyFavorites(Long userId, String targetType, int page, int size);
}
