package com.poemaster.service.point;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.point.PointLogResponse;

public interface PointService {

    /**
     * 增加积分。
     */
    void addPoints(Long userId, Integer points, String sourceType, Long sourceId, String description);

    /**
     * 扣除积分。积分不足时抛出 BusinessException(2004)。
     */
    void deductPoints(Long userId, Integer points, String sourceType, Long sourceId, String description);

    /**
     * 查询当前积分余额。
     */
    Integer getBalance(Long userId);

    /**
     * 分页查询积分流水。
     */
    IPage<PointLogResponse> getLogs(Long userId, long page, long size);
}
