package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class FlowerCommandHistoryResponse {
    private Long id;
    private String keyword;
    private String content;
    private Integer score;
    private String createdAt;
}
