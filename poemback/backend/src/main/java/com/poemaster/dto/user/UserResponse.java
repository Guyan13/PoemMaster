package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserResponse {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String avatarText;
    private String signature;
    private Integer gender;
    private LocalDate birthday;
    private Integer level;
    private String levelType;
    private Integer totalPoints;
    private Integer levelProgress;
    private Integer levelCompleted;
    private Integer totalLevels;
    private Integer contestsJoined;
    private Integer posts;
    private Integer followers;
    private Integer regionalRank;
}
