package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.admin.AdminBannerDTO;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.operation.Banner;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.operation.BannerMapper;
import com.poemaster.service.admin.AdminBannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminBannerServiceImpl implements AdminBannerService {

    private final BannerMapper bannerMapper;

    @Override
    public PageResult<AdminBannerDTO> listBanners(int page, int size, String position) {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<Banner>()
                .eq(Banner::getDeleted, 0)
                .orderByDesc(Banner::getCreatedAt);
        if (position != null && !position.isBlank()) {
            wrapper.eq(Banner::getPosition, position);
        }
        Page<Banner> result = bannerMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::convert).toList(),
                result.getTotal(), page, size);
    }

    @Override
    public AdminBannerDTO getBannerDetail(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null || banner.getDeleted() != 0) {
            throw new BusinessException("Banner不存在");
        }
        return convert(banner);
    }

    @Override
    public void createBanner(AdminBannerDTO dto) {
        Banner b = new Banner();
        b.setTitle(dto.getTitle());
        b.setImageUrl(dto.getImageUrl());
        b.setLinkUrl(dto.getLinkUrl());
        b.setPosition(dto.getPosition());
        b.setSortOrder(dto.getSortOrder());
        b.setStartTime(dto.getStartTime());
        b.setEndTime(dto.getEndTime());
        b.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        bannerMapper.insert(b);
        log.info("管理员创建Banner: bannerId={}", b.getId());
    }

    @Override
    public void updateBanner(Long id, AdminBannerDTO dto) {
        Banner b = bannerMapper.selectById(id);
        if (b == null || b.getDeleted() != 0) {
            throw new BusinessException("Banner不存在");
        }
        b.setTitle(dto.getTitle());
        b.setImageUrl(dto.getImageUrl());
        b.setLinkUrl(dto.getLinkUrl());
        b.setPosition(dto.getPosition());
        b.setSortOrder(dto.getSortOrder());
        b.setStartTime(dto.getStartTime());
        b.setEndTime(dto.getEndTime());
        b.setStatus(dto.getStatus());
        bannerMapper.updateById(b);
        log.info("管理员更新Banner: bannerId={}", id);
    }

    @Override
    public void deleteBanner(Long id) {
        Banner b = bannerMapper.selectById(id);
        if (b == null || b.getDeleted() != 0) {
            throw new BusinessException("Banner不存在");
        }
        bannerMapper.deleteById(id);
        log.info("管理员删除Banner: bannerId={}", id);
    }

    private AdminBannerDTO convert(Banner b) {
        AdminBannerDTO dto = new AdminBannerDTO();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setImageUrl(b.getImageUrl());
        dto.setLinkUrl(b.getLinkUrl());
        dto.setPosition(b.getPosition());
        dto.setSortOrder(b.getSortOrder());
        dto.setStartTime(b.getStartTime());
        dto.setEndTime(b.getEndTime());
        dto.setStatus(b.getStatus());
        return dto;
    }
}
