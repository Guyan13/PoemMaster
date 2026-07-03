package com.poemaster.entity.shop;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_shop_item")
public class ShopItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String category;
    private String name;
    private String description;
    private String rule;
    private Integer points;
    private String icon;
    private Integer stock;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
