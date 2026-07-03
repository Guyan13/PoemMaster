package com.poemaster.enums;

import lombok.Getter;

/**
 * UGC内容审核状态枚举。
 */
@Getter
public enum ContentStatus {

    SUBMITTED("submitted", "已提交，待审核"),
    REVIEWING("reviewing", "审核中"),
    REJECTED("rejected", "已驳回，可修改重提"),
    EDITING("editing", "编辑中"),
    RESUBMITTED("resubmitted", "已重提，待人工审核"),
    APPROVED("approved", "已通过"),
    LOCKED("locked", "永久锁定");

    private final String code;
    private final String desc;

    ContentStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code查找枚举值。
     *
     * @param code 状态码
     * @return 枚举值，未找到时返回null
     */
    public static ContentStatus fromCode(String code) {
        for (ContentStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
