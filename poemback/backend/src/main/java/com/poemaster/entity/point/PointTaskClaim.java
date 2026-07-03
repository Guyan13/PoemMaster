package com.poemaster.entity.point;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_point_task_claim")
public class PointTaskClaim {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long taskId;
    private String status;
    private LocalDateTime claimedAt;
    @TableField("deleted")
    private Integer deleted;
}
