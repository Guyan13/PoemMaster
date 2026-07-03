package com.poemaster.entity.level;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("poemaster_level_textbook")
public class LevelTextbook {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String textbookCode;
    private String moduleId;
    private String name;
    private String status;
    private String description;
    private Integer startLevel;
    private Integer totalLevels;
    private Integer questionCount;
    private Integer sortOrder;
    private Integer enabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
