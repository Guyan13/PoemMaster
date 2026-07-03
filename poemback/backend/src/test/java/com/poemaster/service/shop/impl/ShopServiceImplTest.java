package com.poemaster.service.shop.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.shop.ExchangeRecord;
import com.poemaster.entity.shop.ShopItem;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.shop.ExchangeRecordMapper;
import com.poemaster.mapper.shop.ShopItemMapper;
import com.poemaster.service.point.PointService;
import com.poemaster.service.shop.UserPrivilegeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShopServiceImplTest {

    @Mock
    private ShopItemMapper shopItemMapper;

    @Mock
    private ExchangeRecordMapper exchangeRecordMapper;

    @Mock
    private PointService pointService;

    @Mock
    private UserPrivilegeService userPrivilegeService;

    @InjectMocks
    private ShopServiceImpl shopService;

    @Test
    void listItems_returnsPagedResult() {
        Page<ShopItem> page = new Page<>(1, 10);
        page.setTotal(1);
        ShopItem item = new ShopItem();
        item.setId(1L);
        item.setName("VIP会员");
        page.setRecords(java.util.List.of(item));

        when(shopItemMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = shopService.listItems(1, 10, null);
        assertEquals(1, result.getTotal());
    }

    @Test
    void listItems_withCategory_filtersByCategory() {
        Page<ShopItem> page = new Page<>(1, 10);
        page.setTotal(0);
        page.setRecords(java.util.List.of());

        when(shopItemMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = shopService.listItems(1, 10, "permission");
        assertEquals(0, result.getTotal());
    }

    @Test
    void exchange_success() {
        ShopItem item = new ShopItem();
        item.setId(1L);
        item.setName("VIP会员");
        item.setCategory("permission");
        item.setPoints(100);
        item.setStock(10);
        item.setRule("7天内有效");

        when(shopItemMapper.selectById(1L)).thenReturn(item);
        when(userPrivilegeService.hasValidPrivilege(1L, 1L)).thenReturn(false);
        doNothing().when(pointService).deductPoints(anyLong(), anyInt(), anyString(), anyLong(), anyString());
        when(shopItemMapper.decrementStock(1L)).thenReturn(1);
        when(exchangeRecordMapper.insert(any(ExchangeRecord.class))).thenReturn(1);
        doNothing().when(userPrivilegeService).grantPrivilege(anyLong(), anyLong(), anyString(), any());

        var result = shopService.exchange(1L, 1L);

        assertNotNull(result);
        assertEquals("VIP会员", result.getItemName());
        verify(pointService).deductPoints(1L, 100, "exchange", 1L, "兑换商品：VIP会员");
        verify(shopItemMapper).decrementStock(1L);
        verify(userPrivilegeService).grantPrivilege(1L, 1L, "permission", 7);
    }

    @Test
    void exchange_itemNotFound_throws() {
        when(shopItemMapper.selectById(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> shopService.exchange(1L, 1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void exchange_stockZero_throws() {
        ShopItem item = new ShopItem();
        item.setId(1L);
        item.setName("讲座券");
        item.setCategory("event");
        item.setPoints(80);
        item.setStock(0);

        when(shopItemMapper.selectById(1L)).thenReturn(item);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> shopService.exchange(1L, 1L));
        assertEquals(400, ex.getCode());
    }

    @Test
    void exchange_alreadyExchanged_throws() {
        ShopItem item = new ShopItem();
        item.setId(1L);
        item.setName("VIP会员");
        item.setCategory("permission");
        item.setPoints(100);
        item.setStock(10);

        when(shopItemMapper.selectById(1L)).thenReturn(item);
        when(userPrivilegeService.hasValidPrivilege(1L, 1L)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> shopService.exchange(1L, 1L));
        assertEquals(2006, ex.getCode());
    }

    @Test
    void exchange_concurrentStockDepleted_throws() {
        ShopItem item = new ShopItem();
        item.setId(1L);
        item.setName("讲座券");
        item.setCategory("event");
        item.setPoints(80);
        item.setStock(1);
        item.setRule("讲座前有效");

        when(shopItemMapper.selectById(1L)).thenReturn(item);
        when(userPrivilegeService.hasValidPrivilege(1L, 1L)).thenReturn(false);
        doNothing().when(pointService).deductPoints(anyLong(), anyInt(), anyString(), anyLong(), anyString());
        when(shopItemMapper.decrementStock(1L)).thenReturn(0);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> shopService.exchange(1L, 1L));
        assertEquals(400, ex.getCode());
    }

    @Test
    void exchange_resourceRepeat_success() {
        ShopItem item = new ShopItem();
        item.setId(2L);
        item.setName("诗词典藏包");
        item.setCategory("resource");
        item.setPoints(200);
        item.setStock(-1);
        item.setRule("永久有效");

        when(shopItemMapper.selectById(2L)).thenReturn(item);
        doNothing().when(pointService).deductPoints(anyLong(), anyInt(), anyString(), anyLong(), anyString());
        when(exchangeRecordMapper.insert(any(ExchangeRecord.class))).thenReturn(1);
        doNothing().when(userPrivilegeService).grantPrivilege(anyLong(), anyLong(), anyString(), any());

        var result = shopService.exchange(1L, 2L);

        assertNotNull(result);
        assertEquals("诗词典藏包", result.getItemName());
        verify(userPrivilegeService, never()).hasValidPrivilege(anyLong(), anyLong());
        verify(shopItemMapper, never()).decrementStock(anyLong());
        verify(userPrivilegeService).grantPrivilege(1L, 2L, "resource", null);
    }
}
