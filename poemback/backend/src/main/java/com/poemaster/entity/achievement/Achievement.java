package com.poemaster.entity.achievement;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 成就徽章定义实体。
 */
@Data
@TableName("poemaster_achievement")
public class Achievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;
    private String name;
    private String description;
    private String category;
    private String iconUrl;
    private String conditionDesc;
    private Integer points;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
