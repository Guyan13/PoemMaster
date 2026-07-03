package com.poemaster.controller.shop;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.shop.ExchangeRecordResponse;
import com.poemaster.dto.shop.ShopItemResponse;
import com.poemaster.service.shop.ShopService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @GetMapping("/items")
    public Result<IPage<ShopItemResponse>> listItems(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String category) {
        return Result.success(shopService.listItems(page, size, category));
    }

    @PostMapping("/items/{itemId}/exchange")
    public Result<ExchangeRecordResponse> exchange(@PathVariable Long itemId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(shopService.exchange(userId, itemId));
    }

    @GetMapping("/exchange-records")
    public Result<IPage<ExchangeRecordResponse>> listExchangeRecords(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(shopService.listExchangeRecords(userId, page, size));
    }
}
