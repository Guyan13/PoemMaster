package com.poemaster.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "poemaster.cors")
public class CorsProperties {

    private String allowedOrigins = "http://localhost:5173,http://localhost:8080";
}
