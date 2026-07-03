package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserSettingsResponse {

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
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
