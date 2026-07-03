package com.poemaster.dto.admin;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 绠＄悊鍚庡彴 锟?鍐呭瀹℃牳鍒楄〃/璇︽儏鍝嶅簲浣擄拷?
 * 鑱氬悎鐢ㄦ埛鍩烘湰淇℃伅锛屼究浜庤繍钀ヤ汉鍛樺揩閫熷畾浣嶏拷?
 */
@Data
public class AdminPostDTO {

    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String title;
    private String content;
    private String mediaUrls;
    private String status;
    private Integer reviewCount;
    private LocalDateTime rejectedAt;
    private String reviewRemark;
    private LocalDateTime createdAt;
}
