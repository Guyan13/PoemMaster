package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鍦板浘鎸戞垬瀹炰綋锛屽搴?poemaster_map_challenge 琛ㄣ€?
 */
@Data
@TableName("poemaster_map_challenge")
public class MapChallenge {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long cityId;
    private String status;
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
