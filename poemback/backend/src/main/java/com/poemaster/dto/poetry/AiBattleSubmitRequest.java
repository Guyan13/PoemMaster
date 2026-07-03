package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class AiBattleSubmitRequest {

    private String content;
    private Integer round;
    private Boolean raceMode;
}
