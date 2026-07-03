package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_registration")
public class ContestRegistration {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private Long userId;
    private String status;
    private Integer rankNumber;
    private Integer score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
