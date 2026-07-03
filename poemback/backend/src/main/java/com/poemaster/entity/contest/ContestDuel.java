package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_duel")
public class ContestDuel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private Long playerAId;
    private Long playerBId;
    private Long winnerId;
    private String status;
    private Integer playerAScore;
    private Integer playerBScore;
    private Integer currentRound;
    private Integer totalRounds;
    private String currentKeyword;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
