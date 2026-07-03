package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_question")
public class ContestQuestion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private String stage;
    private String questionType;
    private String content;
    private String options;
    private String answer;
    private Integer score;
    private Integer timeLimitSeconds;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
