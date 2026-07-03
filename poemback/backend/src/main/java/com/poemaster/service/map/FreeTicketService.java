package com.poemaster.service.map;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.FreeTicketSubmitRequest;
import com.poemaster.dto.map.ScenicSpotResponse;

/**
 * 免票专栏服务。
 */
public interface FreeTicketService {

    /**
     * 查询免票景点列表。
     */
    PageResult<ScenicSpotResponse> listSpots(int page, int size, String cityName);

    /**
     * 查询景点详情。
     */
    ScenicSpotResponse getSpotDetail(Long spotId);

    /**
     * 领取免票。
     */
    void claimTicket(Long userId, Long spotId, String answer);

    /**
     * 提交免票任务答案。
     */
    Boolean submitTask(Long userId, Long spotId, FreeTicketSubmitRequest request);
}
