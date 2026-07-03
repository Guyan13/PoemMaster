package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class CreationUpdateRequest {

    private String title;
    private String content;
    private String theme;
}
