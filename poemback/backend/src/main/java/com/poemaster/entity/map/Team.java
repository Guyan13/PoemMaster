package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_team")
public class Team {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String inviteCode;
    private Long leaderId;
    private Integer maxMembers;
    private Integer totalPoints;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
