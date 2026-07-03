package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_final")
public class ContestFinal {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private String status;
    private Integer currentRound;
    private Integer totalRounds;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
