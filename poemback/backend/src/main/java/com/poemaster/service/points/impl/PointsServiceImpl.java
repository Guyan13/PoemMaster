package com.poemaster.service.points.impl;

import com.poemaster.dto.point.ShopCatalogItem;
import com.poemaster.service.points.PointsService;
import com.poemaster.service.user.support.InMemoryUserStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private static final List<ShopCatalogItem> SHOP_ITEMS = List.of(
        new ShopCatalogItem("item-1", "诗词达人徽章", "彰显你的诗词实力", "badge", 500, 100),
        new ShopCatalogItem("item-2", "月度VIP会员", "享受会员专属权益", "vip", 1000, 50),
        new ShopCatalogItem("item-3", "精美头像框", "独特的诗词主题头像框", "avatar_frame", 300, 200),
        new ShopCatalogItem("item-4", "诗词题库扩展包", "解锁更多诗词题目", "question_pack", 800, 80),
        new ShopCatalogItem("item-5", "飞花令专属背景", "飞花令游戏专属背景", "background", 400, 150)
    );

    private static final Map<Long, List<Map<String, Object>>> USER_LOGS = new ConcurrentHashMap<>();

    static {
        USER_LOGS.put(1L, List.of(
            createLog(1, "earn", "完成每日诗词挑战", 50, "2026-05-20 10:30"),
            createLog(2, "earn", "参加飞花令", 20, "2026-05-20 09:15"),
            createLog(3, "spend", "兑换徽章", -500, "2026-05-19 16:45"),
            createLog(4, "earn", "通过等级考试", 200, "2026-05-19 14:20"),
            createLog(5, "earn", "连续签到", 70, "2026-05-18 08:00")
        ));
    }

    private static Map<String, Object> createLog(int id, String type, String description, int points, String time) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", id);
        map.put("type", type);
        map.put("description", description);
        map.put("points", points);
        map.put("time", time);
        return map;
    }

    private final InMemoryUserStore userStore;

    @Override
    public Map<String, Object> getBalance(Long userId) {
        int balance = userStore.getPoints(userId);
        
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("balance", balance);
        result.put("todayEarned", 50 + (int) (Math.random() * 50));
        result.put("totalEarned", balance + 1000);
        return result;
    }

    @Override
    public Map<String, Object> getLogs(Long userId, Integer page, Integer size) {
        List<Map<String, Object>> logs = USER_LOGS.getOrDefault(userId, List.of());
        
        int start = (page - 1) * size;
        int end = Math.min(start + size, logs.size());
        List<Map<String, Object>> list = logs.subList(start, end);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", logs.size());
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    @Override
    public Map<String, Object> getShopItems() {
        List<Map<String, Object>> list = SHOP_ITEMS.stream().map(this::toShopItemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        return result;
    }

    @Override
    public Map<String, Object> exchange(Long userId, String itemId) {
        ShopCatalogItem item = SHOP_ITEMS.stream().filter(i -> i.id().equals(itemId)).findFirst().orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("商品不存在");
        }

        int balance = userStore.getPoints(userId);
        if (balance < item.price()) {
            throw new IllegalArgumentException("积分不足");
        }

        userStore.addPoints(userId, -item.price());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", true);
        result.put("itemId", itemId);
        result.put("itemName", item.name());
        result.put("pointsSpent", item.price());
        result.put("remainingBalance", userStore.getPoints(userId));
        return result;
    }

    private Map<String, Object> toShopItemMap(ShopCatalogItem item) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("itemId", item.id());
        map.put("name", item.name());
        map.put("description", item.description());
        map.put("type", item.type());
        map.put("price", item.price());
        map.put("stock", item.stock());
        return map;
    }
}
