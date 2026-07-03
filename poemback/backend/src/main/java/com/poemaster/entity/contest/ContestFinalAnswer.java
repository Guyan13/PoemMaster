package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_final_answer")
public class ContestFinalAnswer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roundId;
    private Long userId;
    private String userAnswer;
    private Boolean isCorrect;
    private Integer timeMs;
    private Integer score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
