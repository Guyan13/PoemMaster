package com.poemaster.entity.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户设置实体。
 */
@Data
@TableName("poemaster_user_settings")
public class UserSettings {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Boolean notificationComment;
    private Boolean notificationLike;
    private Boolean notificationSystem;
    private Boolean notificationMessage;

    private Boolean privacyProfileVisible;
    private Boolean privacyFollowListVisible;
    private Boolean privacyRecordVisible;

    private String theme;
    private String fontSize;
    private String language;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
