package com.poemaster.dto.interaction;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostResponse {

    private Long id;
    private Long userId;
    private String postType;
    private String title;
    private String content;
    private String mediaUrls;
    private String tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer shares;
    private String status;
    private LocalDateTime createdAt;

    private String nickname;
    private String avatarUrl;
}
