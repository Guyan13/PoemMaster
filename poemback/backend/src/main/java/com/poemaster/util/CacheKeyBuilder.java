package com.poemaster.util;

/**
 * 缓存键构建器。
 *
 * <p>统一缓存键命名规范，防止键冲突与缓存穿透。
 * <ul>
 *   <li>业务前缀 + 实体 + 标识</li>
 *   <li>空值占位符：用于缓存穿透防护（查询无结果时写入短TTL占位符）</li>
 * </ul>
 */
public final class CacheKeyBuilder {

    private CacheKeyBuilder() {
    }

    /** 空值占位符（短 TTL 写入，防止缓存穿透）。 */
    public static final String NULL_VALUE = "__NULL__";

    // ================== 用户 ==================
    public static String user(Long userId) {
        return "user:" + userId;
    }

    // ================== 诗词 ==================
    public static String poetry(Long poetryId) {
        return "poetry:" + poetryId;
    }

    // ================== 排行榜 ==================
    public static String ranking(String levelType) {
        return "ranking:" + levelType;
    }

    // ================== 搜索 ==================
    public static String search(String keyword) {
        return "search:" + keyword;
    }

    // ================== 商城 ==================
    public static String shopItems() {
        return "shop:items";
    }

    // ================== Banner ==================
    public static String banner(String position) {
        return "banner:" + position;
    }

    // ================== 每日推荐 ==================
    public static String recommend(String date) {
        return "recommend:" + date;
    }

    // ================== 考试 ==================
    public static String examQuestions(Long examId) {
        return "level:exam:" + examId + ":questions";
    }

    public static String examUser(Long examId) {
        return "level:exam:" + examId + ":user";
    }

    // ================== 通用 ==================
    public static String withPrefix(String prefix, String key) {
        return prefix + ":" + key;
    }

    /**
     * 判断是否为空值占位符。
     */
    public static boolean isNullValue(Object value) {
        return NULL_VALUE.equals(value);
    }
}
