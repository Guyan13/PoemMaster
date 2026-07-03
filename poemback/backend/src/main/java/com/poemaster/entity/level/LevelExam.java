package com.poemaster.entity.level;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 绛夌骇鑰冭瘯瀹炰綋锛屽搴?poemaster_level_exam 琛ㄣ€?
 */
@Data
@TableName("poemaster_level_exam")
public class LevelExam {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer level;
    private String levelType;
    private String status;
    private Integer totalScore;
    private Integer passingScore;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
