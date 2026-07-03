package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminDailyRecommendDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.recommend.DailyRecommend;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.recommend.DailyRecommendMapper;
import com.poemaster.service.admin.AdminDailyRecommendService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminDailyRecommendServiceImpl implements AdminDailyRecommendService {

    private final DailyRecommendMapper dailyRecommendMapper;

    @Override
    public PageResult<AdminDailyRecommendDTO> listRecommends(int page, int size, String recommendType) {
        LambdaQueryWrapper<DailyRecommend> wrapper = new LambdaQueryWrapper<DailyRecommend>()
                .eq(DailyRecommend::getDeleted, 0)
                .orderByDesc(DailyRecommend::getRecommendDate);
        if (recommendType != null && !recommendType.isBlank()) {
            wrapper.eq(DailyRecommend::getRecommendType, recommendType);
        }
        Page<DailyRecommend> result = dailyRecommendMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::convert).toList(),
                result.getTotal(), page, size);
    }

    @Override
    public AdminDailyRecommendDTO getRecommendDetail(Long id) {
        DailyRecommend r = dailyRecommendMapper.selectById(id);
        if (r == null || r.getDeleted() != 0) {
            throw new BusinessException("推荐内容不存在");
        }
        return convert(r);
    }

    @Override
    public void createRecommend(AdminDailyRecommendDTO dto) {
        DailyRecommend r = new DailyRecommend();
        r.setPoetryId(dto.getPoetryId());
        r.setRecommendType(dto.getRecommendType());
        r.setRecommendDate(dto.getRecommendDate());
        r.setTitle(dto.getTitle());
        r.setDescription(dto.getDescription());
        r.setCoverUrl(dto.getCoverUrl());
        r.setSortOrder(dto.getSortOrder());
        r.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        dailyRecommendMapper.insert(r);
        log.info("管理员创建每日推荐: recommendId={}", r.getId());
    }

    @Override
    public void updateRecommend(Long id, AdminDailyRecommendDTO dto) {
        DailyRecommend r = dailyRecommendMapper.selectById(id);
        if (r == null || r.getDeleted() != 0) {
            throw new BusinessException("推荐内容不存在");
        }
        r.setPoetryId(dto.getPoetryId());
        r.setRecommendType(dto.getRecommendType());
        r.setRecommendDate(dto.getRecommendDate());
        r.setTitle(dto.getTitle());
        r.setDescription(dto.getDescription());
        r.setCoverUrl(dto.getCoverUrl());
        r.setSortOrder(dto.getSortOrder());
        r.setStatus(dto.getStatus());
        dailyRecommendMapper.updateById(r);
        log.info("管理员更新每日推荐: recommendId={}", id);
    }

    @Override
    public void deleteRecommend(Long id) {
        DailyRecommend r = dailyRecommendMapper.selectById(id);
        if (r == null || r.getDeleted() != 0) {
            throw new BusinessException("推荐内容不存在");
        }
        dailyRecommendMapper.deleteById(id);
        log.info("管理员删除每日推荐: recommendId={}", id);
    }

    private AdminDailyRecommendDTO convert(DailyRecommend r) {
        AdminDailyRecommendDTO dto = new AdminDailyRecommendDTO();
        dto.setId(r.getId());
        dto.setPoetryId(r.getPoetryId());
        dto.setRecommendType(r.getRecommendType());
        dto.setRecommendDate(r.getRecommendDate());
        dto.setTitle(r.getTitle());
        dto.setDescription(r.getDescription());
        dto.setCoverUrl(r.getCoverUrl());
        dto.setSortOrder(r.getSortOrder());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }
}
