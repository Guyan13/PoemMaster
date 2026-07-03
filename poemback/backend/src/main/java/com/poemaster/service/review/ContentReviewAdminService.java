package com.poemaster.service.review;

import com.poemaster.enums.ContentType;

import java.util.List;
import java.util.Map;

/**
 * UGC审核管理端查询服务。
 */
public interface ContentReviewAdminService {

    /**
     * 查询待机审内容（status=submitted）。
     *
     * @param contentType 内容类型，null表示全部
     * @param page        页码
     * @param size        每页大小
     * @return 分页结果列表
     */
    List<Map<String, Object>> listPendingMachineReviews(ContentType contentType, int page, int size);

    /**
     * 查询待人工审核内容（status=resubmitted）。
     *
     * @param contentType 内容类型，null表示全部
     * @param page        页码
     * @param size        每页大小
     * @return 分页结果列表
     */
    List<Map<String, Object>> listPendingManualReviews(ContentType contentType, int page, int size);
}
