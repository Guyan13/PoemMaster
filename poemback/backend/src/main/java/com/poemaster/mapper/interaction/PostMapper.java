package com.poemaster.mapper.interaction;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.interaction.Post;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
