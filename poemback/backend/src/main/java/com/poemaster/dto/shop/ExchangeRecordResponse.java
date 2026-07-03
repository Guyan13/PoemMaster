package com.poemaster.dto.shop;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExchangeRecordResponse {

    private Long id;
    private Long itemId;
    private String itemName;
    private Integer points;
    private String status;
    private LocalDateTime createdAt;
}
