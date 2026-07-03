package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.Instant;

@Data
@TableName("poemaster_flower_room")
public class FlowerCommandRoom {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String keyword;
    private String mode;
    private Long hostId;
    private String status;
    private Integer maxPlayers;
    private Instant startedAt;
    private Instant finishedAt;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;
    @TableField("deleted")
    private Integer deleted;
}
