package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 璇楄瘝搴撳疄浣擄紝瀵瑰簲 poemaster_poetry 琛ㄣ€?
 * 涓囬绾ф暟鎹噺锛岄闃舵浣跨敤 PostgreSQL 妯＄硦鎼滅储锛坧g_trgm锛夛紝P2鍐嶈瘎浼?ES銆?
 */
@Data
@TableName("poemaster_poetry")
public class Poetry {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String author;
    private String dynasty;
    private String content;
    private String annotation;
    private String translation;
    private String appreciation;
    private String tags;
    private String imageUrl;
    private String audioUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
