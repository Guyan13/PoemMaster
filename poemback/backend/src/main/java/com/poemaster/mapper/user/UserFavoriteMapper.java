package com.poemaster.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.user.UserFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户收藏数据访问层。
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
}
