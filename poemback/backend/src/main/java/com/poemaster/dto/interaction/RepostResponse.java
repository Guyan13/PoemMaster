package com.poemaster.dto.interaction;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RepostResponse {

    private Long id;
    private Long originalPostId;
    private Long userId;
    private String comment;
    private LocalDateTime createdAt;

    // 鍘熷笘鎽樿锛堝彲閫夋墿灞曪級
    private PostResponse originalPost;
}
