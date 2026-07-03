package com.poemaster.dto.admin;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 管理后台 — Banner 配置 CRUD 传输对象。
 */
@Data
public class AdminBannerDTO {

    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private String position;
    private Integer sortOrder;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
