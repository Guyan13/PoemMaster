package com.poemaster.dto.poetry;

import lombok.Data;

@Data
public class AiProviderStatusResponse {

    private Boolean configured;
    private Boolean disabled;
    private String model;
    private String provider;
    private Boolean imageConfigured;
    private String imageModel;
    private String imageProvider;
}
