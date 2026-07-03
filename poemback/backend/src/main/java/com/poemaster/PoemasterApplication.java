package com.poemaster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 诗达人后端服务入口。
 */
@SpringBootApplication
@EnableScheduling
public class PoemasterApplication {

    public static void main(String[] args) {
        SpringApplication.run(PoemasterApplication.class, args);
    }
}
