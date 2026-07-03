package com.poemaster.dto.shop;

import lombok.Data;

@Data
public class ShopItemResponse {

    private Long id;
    private String category;
    private String name;
    private String description;
    private String rule;
    private Integer points;
    private String icon;
    private Integer stock;
}
