package com.poemaster.dto.contest;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ContestResponse {

    private Long id;
    private String name;
    private String season;
    private String stage;
    private String description;
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private LocalDateTime contestStart;
    private LocalDateTime contestEnd;
    private Integer maxParticipants;
    private Integer entryFeePoints;
    private Boolean isRegistered;
}
