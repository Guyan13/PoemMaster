package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_final_round")
public class ContestFinalRound {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long finalId;
    private Integer roundNumber;
    private Long questionId;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
