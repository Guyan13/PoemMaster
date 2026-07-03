package com.poemaster.dto.level;

import lombok.Data;

/**
 * 过级排行榜条目响应。
 */
@Data
public class LeaderboardEntryResponse {

    /** 排名 */
    private Integer rank;

    /** 用户ID */
    private Long userId;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatarUrl;

    /** 过级等级 */
    private Integer level;

    /** 总积分 */
    private Integer totalPoints;
}
