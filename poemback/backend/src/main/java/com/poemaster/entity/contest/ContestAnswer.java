package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_answer")
public class ContestAnswer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private Long userId;
    private Long questionId;
    private String userAnswer;
    private Boolean isCorrect;
    private Integer score;
    private Integer answerTimeMs;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
