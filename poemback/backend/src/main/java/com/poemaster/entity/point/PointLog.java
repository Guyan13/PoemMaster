package com.poemaster.entity.point;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_point_log")
public class PointLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer points;
    private String sourceType;
    private Long sourceId;
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
