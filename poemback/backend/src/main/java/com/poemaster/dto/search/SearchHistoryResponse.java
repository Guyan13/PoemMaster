package com.poemaster.dto.search;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SearchHistoryResponse {

    private Long id;
    private String keyword;
    private String searchType;
    private LocalDateTime createdAt;
}
