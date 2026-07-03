package com.poemaster.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.user.UserFollow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户关注数据访问层。
 */
@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollow> {
}
