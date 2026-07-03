package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class CreationRankingResponse {
    private Long id;
    private String title;
    private String author;
    private Integer score;
    private Integer likeCount;
}
