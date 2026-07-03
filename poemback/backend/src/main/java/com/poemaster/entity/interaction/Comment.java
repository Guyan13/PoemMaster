package com.poemaster.entity.interaction;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long postId;
    private String targetType;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private String status;
    private Integer reviewCount;
    private LocalDateTime rejectedAt;
    private Long reviewedBy;
    private String reviewRemark;
    private String originalContent;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
