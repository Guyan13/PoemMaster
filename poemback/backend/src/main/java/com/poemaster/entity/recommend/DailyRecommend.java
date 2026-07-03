package com.poemaster.entity.recommend;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 姣忔棩鎺ㄨ崘瀹炰綋锛屽搴?poemaster_daily_recommend 琛ㄣ€?
 */
@Data
@TableName("poemaster_daily_recommend")
public class DailyRecommend {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long poetryId;

    /** solar_term / hot / history_today */
    private String recommendType;

    private LocalDate recommendDate;

    private String title;

    private String description;

    private String coverUrl;

    private Integer sortOrder;

    /** 0绂佺敤 1鍚敤 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
