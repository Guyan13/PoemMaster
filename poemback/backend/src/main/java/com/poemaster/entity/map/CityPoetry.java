package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_city_poetry")
public class CityPoetry {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cityName;
    private String cityCode;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Long poetryId;
    private String description;
    private Integer unlockRadiusMeters;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
