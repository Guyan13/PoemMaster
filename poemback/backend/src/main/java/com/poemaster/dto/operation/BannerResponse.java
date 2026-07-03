package com.poemaster.dto.operation;

import lombok.Data;

/**
 * Banner响应DTO。
 */
@Data
public class BannerResponse {

    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private String position;
    private Integer sortOrder;
}
