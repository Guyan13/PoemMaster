package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_poetry_creation")
public class PoetryCreation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    @TableField(insertStrategy = FieldStrategy.NOT_EMPTY, updateStrategy = FieldStrategy.NOT_EMPTY)
    private String title;
    private String theme;
    private String content;
    private Integer aiScore;
    private String aiComment;
    private Boolean isPublished;
    private Integer likeCount;
    private Integer commentCount;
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
