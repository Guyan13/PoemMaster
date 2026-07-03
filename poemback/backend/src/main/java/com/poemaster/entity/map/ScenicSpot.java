package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鍏嶇エ鏅偣瀹炰綋锛屽搴?poemaster_scenic_spot 琛ㄣ€?
 */
@Data
@TableName("poemaster_scenic_spot")
public class ScenicSpot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String cityName;

    private String location;

    private String poetryIds;

    private String tasks;

    /** ready|doing|passed|locked */
    private String claimedStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
