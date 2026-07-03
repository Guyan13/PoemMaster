package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.user.FavoriteRequest;
import com.poemaster.dto.user.FavoriteResponse;
import com.poemaster.entity.user.UserFavorite;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.UserFavoriteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserFavoriteServiceImplTest {

    @Mock
    private UserFavoriteMapper userFavoriteMapper;

    @InjectMocks
    private UserFavoriteServiceImpl userFavoriteService;

    @Test
    void addFavorite_success() {
        FavoriteRequest request = new FavoriteRequest();
        request.setTargetType("poetry");
        request.setTargetId(1L);

        when(userFavoriteMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(userFavoriteMapper.insert(any(UserFavorite.class))).thenAnswer(inv -> {
            UserFavorite f = inv.getArgument(0);
            f.setId(100L);
            return 1;
        });

        FavoriteResponse response = userFavoriteService.addFavorite(1L, request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("poetry", response.getTargetType());
        assertEquals(1L, response.getTargetId());
        verify(userFavoriteMapper).insert(any(UserFavorite.class));
    }

    @Test
    void addFavorite_duplicate_throws409() {
        FavoriteRequest request = new FavoriteRequest();
        request.setTargetType("poetry");
        request.setTargetId(1L);

        UserFavorite exist = new UserFavorite();
        exist.setId(100L);
        when(userFavoriteMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userFavoriteService.addFavorite(1L, request));
        assertEquals(409, ex.getCode());
        verify(userFavoriteMapper, never()).insert(any());
    }

    @Test
    void removeFavorite_success() {
        UserFavorite favorite = new UserFavorite();
        favorite.setId(100L);
        favorite.setUserId(1L);
        favorite.setDeleted(0);

        when(userFavoriteMapper.selectById(100L)).thenReturn(favorite);

        userFavoriteService.removeFavorite(1L, 100L);

        verify(userFavoriteMapper).deleteById(100L);
    }

    @Test
    void removeFavorite_notFound_throws404() {
        when(userFavoriteMapper.selectById(100L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userFavoriteService.removeFavorite(1L, 100L));
        assertEquals(404, ex.getCode());
        verify(userFavoriteMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void removeFavorite_notOwner_throws403() {
        UserFavorite favorite = new UserFavorite();
        favorite.setId(100L);
        favorite.setUserId(2L);
        favorite.setDeleted(0);

        when(userFavoriteMapper.selectById(100L)).thenReturn(favorite);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userFavoriteService.removeFavorite(1L, 100L));
        assertEquals(403, ex.getCode());
        verify(userFavoriteMapper, never()).deleteById(any(Long.class));
    }

    @Test
    void listMyFavorites_success() {
        UserFavorite f1 = new UserFavorite();
        f1.setId(1L);
        f1.setUserId(1L);
        f1.setTargetType("poetry");
        f1.setTargetId(10L);

        Page<UserFavorite> pageResult = new Page<>(1, 10);
        pageResult.setRecords(List.of(f1));
        pageResult.setTotal(1);

        when(userFavoriteMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);

        var result = userFavoriteService.listMyFavorites(1L, null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(1L, result.getTotal());
    }

    @Test
    void listMyFavorites_withTargetTypeFilter() {
        Page<UserFavorite> pageResult = new Page<>(1, 10);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0);

        when(userFavoriteMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);

        var result = userFavoriteService.listMyFavorites(1L, "post", 1, 10);

        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
    }
}
