package com.poemaster.entity.point;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_point_task")
public class PointTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String description;
    private String taskType;
    private Integer points;
    private Integer requiredCount;
    private String icon;
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
