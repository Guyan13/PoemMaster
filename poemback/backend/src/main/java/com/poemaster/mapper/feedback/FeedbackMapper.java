package com.poemaster.mapper.feedback;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.feedback.Feedback;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {
}
