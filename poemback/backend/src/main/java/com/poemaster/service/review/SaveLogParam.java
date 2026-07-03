package com.poemaster.service.review;

import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * 审核日志保存参数封装，避免方法参数过多。
 */
@SuppressWarnings("checkstyle:ParameterNumber")
@Getter
public class SaveLogParam {

    private final ContentType contentType;
    private final Long targetId;
    private final String action;
    private final ContentStatus from;
    private final ContentStatus to;
    private final Long reviewerId;
    private final String remark;
    private final BigDecimal similarity;

    public SaveLogParam(ContentType contentType, Long targetId, String action,
                 ContentStatus from, ContentStatus to, Long reviewerId,
                 String remark, BigDecimal similarity) {
        this.contentType = contentType;
        this.targetId = targetId;
        this.action = action;
        this.from = from;
        this.to = to;
        this.reviewerId = reviewerId;
        this.remark = remark;
        this.similarity = similarity;
    }
}
