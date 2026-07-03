package com.poemaster.entity.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 瀹炲悕璁よ瘉瀹炰綋锛屽搴?poemaster_identity_verify 琛ㄣ€?
 *
 * @author PoemasterTeam
 */
@Data
@TableName("poemaster_identity_verify")
public class IdentityVerify {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 鐢ㄦ埛ID锛屽敮涓€ */
    private Long userId;

    /** 鐪熷疄濮撳悕 */
    private String realName;

    /** 韬唤璇佸彿 */
    private String idCard;

    /** 鎵嬫満鍙?*/
    private String phone;

    /** 璁よ瘉鐘舵€侊細pending | success | failed */
    private String status;

    /** 璁よ瘉閫氳繃鏃堕棿 */
    private LocalDateTime verifiedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
