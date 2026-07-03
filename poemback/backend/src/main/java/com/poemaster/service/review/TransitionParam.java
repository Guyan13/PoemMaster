package com.poemaster.service.review;

import com.poemaster.enums.ContentStatus;
import lombok.Getter;

/**
 * 审核状态流转参数封装，避免方法参数过多。
 */
@Getter
public class TransitionParam {

    private final ContentStatus expectedFrom;
    private final ContentStatus to;
    private final Long reviewerId;
    private final String remark;
    private final String action;

    public TransitionParam(ContentStatus expectedFrom, ContentStatus to,
                    Long reviewerId, String remark, String action) {
        this.expectedFrom = expectedFrom;
        this.to = to;
        this.reviewerId = reviewerId;
        this.remark = remark;
        this.action = action;
    }
}
