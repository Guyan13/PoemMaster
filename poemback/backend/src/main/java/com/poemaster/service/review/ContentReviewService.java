package com.poemaster.service.review;

import com.poemaster.enums.ContentType;

/**
 * UGC内容审核服务。
 */
public interface ContentReviewService {

    /**
     * 提交内容进入审核队列（初始为机审）。
     */
    void submit(ContentType contentType, Long targetId, Long userId, String content);

    /**
     * 机审通过。
     */
    void machineApprove(ContentType contentType, Long targetId);

    /**
     * 机审驳回。
     */
    void machineReject(ContentType contentType, Long targetId, String remark);

    /**
     * 用户修改后重提内容。
     *
     * @throws com.poemaster.exception.BusinessException 超时、次数超限或相似度过高
     */
    void resubmit(ContentType contentType, Long targetId, Long userId, String newContent);

    /**
     * 人工审核通过。
     */
    void manualApprove(ContentType contentType, Long targetId, Long reviewerId, String remark);

    /**
     * 人工审核驳回。
     */
    void manualReject(ContentType contentType, Long targetId, Long reviewerId, String remark);

    /**
     * 将字符串编码解析为 ContentType 枚举。
     *
     * @param code 内容类型编码，如 "post"
     * @return 对应的 ContentType 枚举值
     * @throws com.poemaster.exception.BusinessException 不支持的编码
     */
    default ContentType parseContentType(String code) {
        for (ContentType ct : ContentType.values()) {
            if (ct.getCode().equals(code)) {
                return ct;
            }
        }
        throw new com.poemaster.exception.BusinessException("不支持的内容类型: " + code);
    }
}
