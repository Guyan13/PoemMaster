package com.poemaster.entity.learning;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("poemaster_learning_plan")
public class LearningPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String title;
    private String freq;
    private LocalTime remindTime;
    private Integer done;
    private Integer total;
    private Boolean enabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
