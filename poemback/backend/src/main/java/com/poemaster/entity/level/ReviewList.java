package com.poemaster.entity.level;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 澶嶄範娓呭崟瀹炰綋銆?
 */
@Data
@TableName("poemaster_review_list")
public class ReviewList {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long questionId;
    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
