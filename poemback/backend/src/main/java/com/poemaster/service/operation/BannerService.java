package com.poemaster.service.operation;

import com.poemaster.dto.operation.BannerResponse;
import java.util.List;

/**
 * Banner/活动配置服务。
 */
public interface BannerService {

    /**
     * 查询当前生效的 Banner 列表。
     */
    List<BannerResponse> getActiveBanners(String position);
}
