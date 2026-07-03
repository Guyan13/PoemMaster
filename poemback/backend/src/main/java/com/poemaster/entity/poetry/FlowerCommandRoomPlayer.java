package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.Instant;

@Data
@TableName("poemaster_flower_room_player")
public class FlowerCommandRoomPlayer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roomId;
    private Long userId;
    private Boolean isReady;
    private Integer score;
    private Boolean eliminated;
    private Boolean forfeited;
    private Instant joinedAt;
    @TableField("deleted")
    private Integer deleted;
}
