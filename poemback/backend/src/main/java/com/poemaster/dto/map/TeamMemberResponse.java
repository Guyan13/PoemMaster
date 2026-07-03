package com.poemaster.dto.map;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TeamMemberResponse {

    private Long userId;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String role;
    private LocalDateTime joinedAt;
}
