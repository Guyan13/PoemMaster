package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_final_participant")
public class ContestFinalParticipant {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long finalId;
    private Long userId;
    private Integer quizScore;
    private Integer creationScore;
    private Integer totalScore;
    private Integer rankNumber;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
