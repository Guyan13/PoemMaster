package com.poemaster.service.operation.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.operation.BannerResponse;
import com.poemaster.entity.operation.Banner;
import com.poemaster.mapper.operation.BannerMapper;
import com.poemaster.service.operation.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<BannerResponse> getActiveBanners(String position) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .le(Banner::getStartTime, now)
                .ge(Banner::getEndTime, now)
                .eq(Banner::getDeleted, 0)
                .orderByAsc(Banner::getSortOrder);
        if (position != null && !position.isBlank()) {
            wrapper.eq(Banner::getPosition, position);
        }
        List<Banner> list = bannerMapper.selectList(wrapper);
        return list.stream().map(this::convert).toList();
    }

    private BannerResponse convert(Banner b) {
        BannerResponse dto = new BannerResponse();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setImageUrl(b.getImageUrl());
        dto.setLinkUrl(b.getLinkUrl());
        dto.setPosition(b.getPosition());
        dto.setSortOrder(b.getSortOrder());
        return dto;
    }
}
