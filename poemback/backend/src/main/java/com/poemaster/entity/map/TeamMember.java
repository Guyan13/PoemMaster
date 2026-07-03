package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_team_member")
public class TeamMember {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long teamId;
    private Long userId;
    private String role;

    private LocalDateTime joinedAt;
    @TableField("deleted")
    private Integer deleted;
}
