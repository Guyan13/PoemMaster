package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class MatchRequest {
    private String keyword;
    private String mode;
}
