package com.poemaster.entity.level;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 排行榜历史归档。
 */
@Data
@TableName("poemaster_leaderboard_history")
public class LeaderboardHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String boardType;
    private String periodType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String levelType;
    private Integer levelValue;
    private Integer rankNumber;
    private Integer score;
    private LocalDateTime createdAt;
}
