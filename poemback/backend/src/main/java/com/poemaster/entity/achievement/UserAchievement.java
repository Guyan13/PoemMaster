package com.poemaster.entity.achievement;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鐢ㄦ埛鑾峰緱鎴愬氨璁板綍瀹炰綋銆?
 */
@Data
@TableName("poemaster_user_achievement")
public class UserAchievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long achievementId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime grantedAt;
    @TableField("deleted")
    private Integer deleted;
}
