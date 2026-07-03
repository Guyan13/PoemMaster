package com.poemaster.entity.interaction;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_post_repost")
public class PostRepost {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long originalPostId;
    private Long userId;
    private String comment;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
