package com.poemaster.dto.map;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 免票领取记录响应DTO。
 */
@Data
public class FreeTicketClaimResponse {

    private Long id;
    private Long spotId;
    private String spotName;
    private String status;
    private LocalDateTime claimedAt;
}
