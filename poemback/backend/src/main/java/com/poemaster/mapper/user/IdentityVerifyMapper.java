package com.poemaster.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.user.IdentityVerify;
import org.apache.ibatis.annotations.Mapper;

/**
 * 实名认证 Mapper。
 *
 * @author PoemasterTeam
 */
@Mapper
public interface IdentityVerifyMapper extends BaseMapper<IdentityVerify> {
}
