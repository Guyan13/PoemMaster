package com.poemaster.entity.review;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 内容审核记录实体。
 */
@Data
@TableName("poemaster_content_review_log")
public class ContentReviewLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String targetType;
    private Long targetId;
    private String action;
    private String fromStatus;
    private String toStatus;
    private Long reviewerId;
    private String remark;
    private BigDecimal similarity;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
