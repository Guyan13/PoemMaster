package com.poemaster.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.user.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问层。
 * 为什么继承 BaseMapper：MyBatis-Plus 提供通用 CRUD，减少样板代码。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
