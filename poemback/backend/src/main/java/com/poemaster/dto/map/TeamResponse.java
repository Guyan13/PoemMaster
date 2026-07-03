package com.poemaster.dto.map;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TeamResponse {

    private Long id;
    private String name;
    private String inviteCode;
    private Long leaderId;
    private Integer maxMembers;
    private Integer totalPoints;
    private List<TeamMemberResponse> members;
    private LocalDateTime createdAt;
}
