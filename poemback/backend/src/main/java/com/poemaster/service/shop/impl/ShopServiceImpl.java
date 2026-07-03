package com.poemaster.service.shop.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.shop.ExchangeRecordResponse;
import com.poemaster.dto.shop.ShopItemResponse;
import com.poemaster.entity.shop.ExchangeRecord;
import com.poemaster.entity.shop.ShopItem;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.shop.ExchangeRecordMapper;
import com.poemaster.mapper.shop.ShopItemMapper;
import com.poemaster.service.point.PointService;
import com.poemaster.service.shop.ShopService;
import com.poemaster.service.shop.UserPrivilegeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopServiceImpl implements ShopService {

    private final ShopItemMapper shopItemMapper;
    private final ExchangeRecordMapper exchangeRecordMapper;
    private final PointService pointService;
    private final UserPrivilegeService userPrivilegeService;

    @Override
    public IPage<ShopItemResponse> listItems(long page, long size, String category) {
        Page<ShopItem> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ShopItem> wrapper = new LambdaQueryWrapper<ShopItem>()
                .orderByDesc(ShopItem::getCreatedAt);
        if (category != null && !category.isBlank()) {
            wrapper.eq(ShopItem::getCategory, category);
        }
        return shopItemMapper.selectPage(pageParam, wrapper)
                .convert(this::convertItem);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeRecordResponse exchange(Long userId, Long itemId) {
        ShopItem item = shopItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (item.getStock() != null && item.getStock() >= 0 && item.getStock() == 0) {
            throw new BusinessException(400, "商品库存不足");
        }

        // 非资源类商品检查是否已兑换过
        if (!"resource".equals(item.getCategory())) {
            boolean hasValid = userPrivilegeService.hasValidPrivilege(userId, itemId);
            if (hasValid) {
                throw new BusinessException(2006, "已兑换过该商品");
            }
        }

        // 扣除积分
        pointService.deductPoints(userId, item.getPoints(), "exchange", itemId, "兑换商品：" + item.getName());

        // 原子扣减库存（仅有限库存商品）
        if (item.getStock() != null && item.getStock() > 0) {
            int affected = shopItemMapper.decrementStock(itemId);
            if (affected == 0) {
                throw new BusinessException(400, "商品库存不足");
            }
        }

        // 记录兑换
        ExchangeRecord record = new ExchangeRecord();
        record.setUserId(userId);
        record.setItemId(itemId);
        record.setPoints(item.getPoints());
        record.setStatus("completed");
        exchangeRecordMapper.insert(record);

        // 发放权益
        Integer validDays = parseValidDays(item.getRule());
        userPrivilegeService.grantPrivilege(userId, itemId, item.getCategory(), validDays);

        return convertRecord(record, item);
    }

    @Override
    public IPage<ExchangeRecordResponse> listExchangeRecords(Long userId, long page, long size) {
        Page<ExchangeRecord> pageParam = new Page<>(page, size);
        return exchangeRecordMapper.selectPage(pageParam,
                        new LambdaQueryWrapper<ExchangeRecord>()
                                .eq(ExchangeRecord::getUserId, userId)
                                .orderByDesc(ExchangeRecord::getCreatedAt))
                .convert(r -> convertRecord(r, null));
    }

    private ShopItemResponse convertItem(ShopItem item) {
        ShopItemResponse r = new ShopItemResponse();
        r.setId(item.getId());
        r.setCategory(item.getCategory());
        r.setName(item.getName());
        r.setDescription(item.getDescription());
        r.setRule(item.getRule());
        r.setPoints(item.getPoints());
        r.setIcon(item.getIcon());
        r.setStock(item.getStock());
        return r;
    }

    private ExchangeRecordResponse convertRecord(ExchangeRecord record, ShopItem item) {
        ExchangeRecordResponse r = new ExchangeRecordResponse();
        r.setId(record.getId());
        r.setItemId(record.getItemId());
        r.setItemName(item != null ? item.getName() : null);
        r.setPoints(record.getPoints());
        r.setStatus(record.getStatus());
        r.setCreatedAt(record.getCreatedAt());
        return r;
    }

    private Integer parseValidDays(String rule) {
        if (rule == null || !rule.contains("天")) {
            return null;
        }
        try {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)天");
            java.util.regex.Matcher matcher = pattern.matcher(rule);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        } catch (Exception e) {
            log.warn("解析商品有效期规则失败: {}", e.getMessage());
        }
        return null;
    }
}
