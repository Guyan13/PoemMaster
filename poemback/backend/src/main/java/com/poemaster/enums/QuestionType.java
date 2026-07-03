package com.poemaster.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 过级题库题型枚举。
 * professional 版覆盖 CHOICE / FILL_BLANK / RECITE / APPRECIATION / CREATION；
 * international 版覆盖全部八种题型。
 */
@Getter
@RequiredArgsConstructor
public enum QuestionType {

    CHOICE("choice", "选择题"),
    MATCH("match", "连线题"),
    PINYIN("pinyin", "拼音标注"),
    TRANSLATION("translation", "翻译题"),
    FILL_BLANK("fill_blank", "填空题"),
    RECITE("recite", "默写题"),
    APPRECIATION("appreciation", "赏析题"),
    CREATION("creation", "创作题");

    private final String code;
    private final String description;

    public static QuestionType fromCode(String code) {
        for (QuestionType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
}
