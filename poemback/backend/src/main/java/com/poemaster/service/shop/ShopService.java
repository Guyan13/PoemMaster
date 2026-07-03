package com.poemaster.service.shop;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.shop.ExchangeRecordResponse;
import com.poemaster.dto.shop.ShopItemResponse;

public interface ShopService {

    IPage<ShopItemResponse> listItems(long page, long size, String category);

    ExchangeRecordResponse exchange(Long userId, Long itemId);

    IPage<ExchangeRecordResponse> listExchangeRecords(Long userId, long page, long size);
}
