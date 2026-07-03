package com.poemaster.service.recommend.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.recommend.DailyRecommendResponse;
import com.poemaster.entity.recommend.DailyRecommend;
import com.poemaster.mapper.recommend.DailyRecommendMapper;
import com.poemaster.service.recommend.DailyRecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyRecommendServiceImpl implements DailyRecommendService {

    private final DailyRecommendMapper dailyRecommendMapper;

    @Override
    public List<DailyRecommendResponse> getDailyRecommends(LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        List<DailyRecommend> list = dailyRecommendMapper.selectList(
                new LambdaQueryWrapper<DailyRecommend>()
                        .eq(DailyRecommend::getRecommendDate, date)
                        .eq(DailyRecommend::getStatus, 1)
                        .eq(DailyRecommend::getDeleted, 0)
                        .orderByAsc(DailyRecommend::getSortOrder));
        return list.stream().map(this::convert).toList();
    }

    private DailyRecommendResponse convert(DailyRecommend r) {
        DailyRecommendResponse dto = new DailyRecommendResponse();
        dto.setId(r.getId());
        dto.setPoetryId(r.getPoetryId());
        dto.setRecommendType(r.getRecommendType());
        dto.setRecommendDate(r.getRecommendDate());
        dto.setTitle(r.getTitle());
        dto.setDescription(r.getDescription());
        dto.setCoverUrl(r.getCoverUrl());
        dto.setSortOrder(r.getSortOrder());
        return dto;
    }
}
