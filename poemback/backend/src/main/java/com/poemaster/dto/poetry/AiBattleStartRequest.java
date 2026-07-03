package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class AiBattleStartRequest {

    private String keyword;
    private String difficulty;
    private String nickname;
}
