package com.poemaster.mapper.poetry;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.poetry.Poetry;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PoetryMapper extends BaseMapper<Poetry> {
}
