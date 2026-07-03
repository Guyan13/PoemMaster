package com.poemaster.enums;

import lombok.Getter;

/**
 * UGC内容类型枚举。
 */
@Getter
public enum ContentType {

    POST("post", "帖子"),
    COMMENT("comment", "评论"),
    POETRY_CREATION("poetry_creation", "诗词创作");

    private final String code;
    private final String desc;

    ContentType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
