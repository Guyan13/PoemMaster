package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest_duel_round")
public class ContestDuelRound {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long duelId;
    private Integer roundNumber;
    private String keyword;
    private String playerAAnswer;
    private String playerBAnswer;
    private Boolean playerAValid;
    private Boolean playerBValid;
    private Integer playerATimeMs;
    private Integer playerBTimeMs;
    private Long roundWinnerId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
