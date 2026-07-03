package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.FreeTicketSubmitRequest;
import com.poemaster.dto.map.ScenicSpotResponse;
import com.poemaster.entity.map.FreeTicketClaim;
import com.poemaster.entity.map.ScenicSpot;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.FreeTicketClaimMapper;
import com.poemaster.mapper.map.ScenicSpotMapper;
import com.poemaster.service.map.FreeTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FreeTicketServiceImpl implements FreeTicketService {

    private final ScenicSpotMapper scenicSpotMapper;
    private final FreeTicketClaimMapper freeTicketClaimMapper;

    @Override
    public PageResult<ScenicSpotResponse> listSpots(int page, int size, String cityName) {
        LambdaQueryWrapper<ScenicSpot> wrapper = new LambdaQueryWrapper<ScenicSpot>()
                .eq(ScenicSpot::getDeleted, 0)
                .orderByDesc(ScenicSpot::getCreatedAt);
        if (cityName != null && !cityName.isBlank()) {
            wrapper.eq(ScenicSpot::getCityName, cityName);
        }
        Page<ScenicSpot> result = scenicSpotMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::convert).toList(),
                result.getTotal(), page, size);
    }

    @Override
    public ScenicSpotResponse getSpotDetail(Long spotId) {
        ScenicSpot spot = scenicSpotMapper.selectById(spotId);
        if (spot == null || spot.getDeleted() != 0) {
            throw new BusinessException("景点不存在");
        }
        return convert(spot);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimTicket(Long userId, Long spotId, String answer) {
        ScenicSpot spot = scenicSpotMapper.selectById(spotId);
        if (spot == null || spot.getDeleted() != 0) {
            throw new BusinessException("景点不存在");
        }
        if (answer == null || answer.isBlank()) {
            throw new BusinessException("请完成挑战任务");
        }
        // 简单校验：答案非空即可通过（实际可扩展为与 tasks 中答案比对）
        Long existing = freeTicketClaimMapper.selectCount(
                new LambdaQueryWrapper<FreeTicketClaim>()
                        .eq(FreeTicketClaim::getUserId, userId)
                        .eq(FreeTicketClaim::getSpotId, spotId)
                        .eq(FreeTicketClaim::getDeleted, 0));
        if (existing > 0) {
            throw new BusinessException("已领取过该景点免票");
        }
        FreeTicketClaim claim = new FreeTicketClaim();
        claim.setUserId(userId);
        claim.setSpotId(spotId);
        claim.setStatus("claimed");
        claim.setClaimedAt(LocalDateTime.now());
        freeTicketClaimMapper.insert(claim);
    }

    @Override
    public Boolean submitTask(Long userId, Long spotId, FreeTicketSubmitRequest request) {
        ScenicSpot spot = scenicSpotMapper.selectById(spotId);
        if (spot == null || spot.getDeleted() != 0) {
            throw new BusinessException("景点不存在");
        }
        if (request.getAnswer() == null || request.getAnswer().isBlank()) {
            throw new BusinessException("答案不能为空");
        }
        return true;
    }

    private ScenicSpotResponse convert(ScenicSpot s) {
        ScenicSpotResponse dto = new ScenicSpotResponse();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setCityName(s.getCityName());
        dto.setLocation(s.getLocation());
        dto.setPoetryIds(s.getPoetryIds());
        dto.setTasks(s.getTasks());
        dto.setClaimedStatus(s.getClaimedStatus());
        return dto;
    }
}
