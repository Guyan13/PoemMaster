package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.ScenicSpotResponse;
import com.poemaster.entity.map.FreeTicketClaim;
import com.poemaster.entity.map.ScenicSpot;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.FreeTicketClaimMapper;
import com.poemaster.mapper.map.ScenicSpotMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FreeTicketServiceImplTest {

    @Mock
    private ScenicSpotMapper scenicSpotMapper;
    @Mock
    private FreeTicketClaimMapper freeTicketClaimMapper;

    @InjectMocks
    private FreeTicketServiceImpl freeTicketService;

    @Test
    void listSpots_withCityName_returnsFilteredPage() {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(1L);
        spot.setName("黄鹤楼");
        spot.setCityName("武汉");
        spot.setLocation("武昌区蛇山西坡");
        spot.setClaimedStatus("ready");
        spot.setDeleted(0);

        when(scenicSpotMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(new Page<ScenicSpot>(1, 10).setRecords(List.of(spot)).setTotal(1));

        PageResult<ScenicSpotResponse> result = freeTicketService.listSpots(1, 10, "武汉");

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals("黄鹤楼", result.getList().get(0).getName());
    }

    @Test
    void getSpotDetail_exists_returnsDetail() {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(1L);
        spot.setName("岳阳楼");
        spot.setCityName("岳阳");
        spot.setClaimedStatus("ready");
        spot.setDeleted(0);

        when(scenicSpotMapper.selectById(1L)).thenReturn(spot);

        ScenicSpotResponse result = freeTicketService.getSpotDetail(1L);

        assertNotNull(result);
        assertEquals("岳阳楼", result.getName());
    }

    @Test
    void getSpotDetail_notExists_throws() {
        when(scenicSpotMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> freeTicketService.getSpotDetail(1L));
    }

    @Test
    void claimTicket_success() {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(1L);
        spot.setName("滕王阁");
        spot.setClaimedStatus("ready");
        spot.setDeleted(0);

        when(scenicSpotMapper.selectById(1L)).thenReturn(spot);
        when(freeTicketClaimMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        assertDoesNotThrow(() -> freeTicketService.claimTicket(1L, 1L, "落霞与孤鹜齐飞"));
        verify(freeTicketClaimMapper).insert(any(FreeTicketClaim.class));
    }

    @Test
    void claimTicket_alreadyClaimed_throws() {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(1L);
        spot.setName("滕王阁");
        spot.setClaimedStatus("ready");
        spot.setDeleted(0);

        when(scenicSpotMapper.selectById(1L)).thenReturn(spot);
        when(freeTicketClaimMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        assertThrows(BusinessException.class, () -> freeTicketService.claimTicket(1L, 1L, "答案"));
    }

    @Test
    void claimTicket_blankAnswer_throws() {
        ScenicSpot spot = new ScenicSpot();
        spot.setId(1L);
        spot.setName("滕王阁");
        spot.setDeleted(0);

        when(scenicSpotMapper.selectById(1L)).thenReturn(spot);

        assertThrows(BusinessException.class, () -> freeTicketService.claimTicket(1L, 1L, ""));
    }
}
