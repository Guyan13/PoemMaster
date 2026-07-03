package com.poemaster.mapper.interaction;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.interaction.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
