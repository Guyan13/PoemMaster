package com.poemaster.entity.report;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_report")
public class Report {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reasonType;
    private String description;
    private String status;
    private Long handlerId;
    private String result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;
    @TableField("deleted")
    private Integer deleted;
}
