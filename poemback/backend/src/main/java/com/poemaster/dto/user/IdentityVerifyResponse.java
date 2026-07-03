package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class IdentityVerifyResponse {

    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String phone;
    private String status;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime verifiedAt;
}
