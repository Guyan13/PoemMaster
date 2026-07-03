package com.poemaster.dto.admin;

import lombok.Data;
import java.time.Instant;

/**
 * 绠＄悊鍚庡彴 鈥?鐢ㄦ埛鍒楄〃/璇︽儏鍝嶅簲浣撱€?
 * 灞忚斀 passwordHash 绛夋晱鎰熷瓧娈点€?
 */
@Data
public class AdminUserDTO {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String email;
    private Integer gender;
    private Integer status;
    private Integer professionalLevel;
    private Integer internationalLevel;
    private Integer totalPoints;
    private Instant createdAt;
}
