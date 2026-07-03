package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 赛事阶段推进日志。
 */
@Data
@TableName("poemaster_contest_stage_log")
public class ContestStageLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contestId;
    private String oldStage;
    private String newStage;
    private String triggeredBy;
    private String reason;
    private LocalDateTime createdAt;
}
