package com.poemaster.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.user.UserSettings;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserSettingsMapper extends BaseMapper<UserSettings> {
}
