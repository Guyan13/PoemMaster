package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_city_occupation")
public class CityOccupation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cityPoetryId;
    private Long userId;
    private Long teamId;
    private LocalDateTime occupiedAt;
    private Integer pointsEarned;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
