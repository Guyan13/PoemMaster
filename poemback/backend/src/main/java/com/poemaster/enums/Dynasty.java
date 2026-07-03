package com.poemaster.enums;

import lombok.Getter;

@Getter
public enum Dynasty {

    TANG("唐"),
    SONG("宋"),
    YUAN("元"),
    MING("明"),
    QING("清"),
    MODERN("现代"),
    OTHER("其他");

    private final String name;

    Dynasty(String name) {
        this.name = name;
    }
}
