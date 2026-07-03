package com.poemaster.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FavoriteResponse {

    private Long id;
    private Long userId;
    private Long targetId;
    private String targetType;
    private String targetTitle;
    private String targetAuthor;
    private String targetDynasty;
    private LocalDateTime createdAt;
}
