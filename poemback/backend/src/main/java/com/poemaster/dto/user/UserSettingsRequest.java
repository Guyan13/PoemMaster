package com.poemaster.dto.user;

import lombok.Data;

/**
 * 用户设置更新请求体（按需部分更新，所有字段均为可选）。
 */
@Data
public class UserSettingsRequest {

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
}
