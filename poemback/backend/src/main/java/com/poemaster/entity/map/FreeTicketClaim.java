package com.poemaster.entity.map;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鍏嶇エ棰嗗彇璁板綍瀹炰綋锛屽搴?poemaster_free_ticket_claim 琛ㄣ€?
 */
@Data
@TableName("poemaster_free_ticket_claim")
public class FreeTicketClaim {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long spotId;

    /** claimed|used|expired */
    private String status;

    private LocalDateTime claimedAt;
    @TableField("deleted")
    private Integer deleted;
}
