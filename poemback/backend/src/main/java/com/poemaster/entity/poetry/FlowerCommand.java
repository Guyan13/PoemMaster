package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 椋炶姳浠よ褰曞疄浣擄紝瀵瑰簲 poemaster_flower_command 琛ㄣ€?
 */
@Data
@TableName("poemaster_flower_command")
public class FlowerCommand {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String keyword;
    private String inputPoetry;
    private Boolean isValid;
    private Integer score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
