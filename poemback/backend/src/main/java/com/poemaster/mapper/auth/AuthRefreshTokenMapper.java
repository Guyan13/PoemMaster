package com.poemaster.mapper.auth;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.auth.AuthRefreshToken;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthRefreshTokenMapper extends BaseMapper<AuthRefreshToken> {
}
