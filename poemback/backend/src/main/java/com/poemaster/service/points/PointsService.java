package com.poemaster.service.points;

import java.util.Map;

public interface PointsService {

    Map<String, Object> getBalance(Long userId);

    Map<String, Object> getLogs(Long userId, Integer page, Integer size);

    Map<String, Object> getShopItems();

    Map<String, Object> exchange(Long userId, String itemId);
}
