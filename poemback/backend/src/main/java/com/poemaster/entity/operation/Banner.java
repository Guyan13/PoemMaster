package com.poemaster.entity.operation;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Banner/娲诲姩閰嶇疆瀹炰綋锛屽搴?poemaster_banner 琛ㄣ€?
 */
@Data
@TableName("poemaster_banner")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String imageUrl;

    private String linkUrl;

    /** home / activity / profile */
    private String position;

    private Integer sortOrder;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /** 0绂佺敤 1鍚敤 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
