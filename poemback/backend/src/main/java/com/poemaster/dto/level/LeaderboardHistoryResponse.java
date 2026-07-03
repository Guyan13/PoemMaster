package com.poemaster.dto.level;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaderboardHistoryResponse {

    private Long id;
    private String boardType;
    private String periodType;
    private LocalDate periodValue;
    private String title;
    private Integer rankNumber;
    private String topThreeJson;
    private String fullRankingJson;
    private String snapshot;
    private LocalDateTime createdAt;
}
