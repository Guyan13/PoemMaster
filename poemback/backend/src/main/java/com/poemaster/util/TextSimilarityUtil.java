package com.poemaster.util;

import java.util.HashSet;
import java.util.Set;

/**
 * 文本相似度工具类。
 * 基于字符级2-gram Jaccard相似度，用于UGC重提内容差异检测。
 */
public final class TextSimilarityUtil {

    private TextSimilarityUtil() {
    }

    /**
     * 计算两个文本的Jaccard相似度（百分比）。
     *
     * @param text1 原文
     * @param text2 新文本
     * @return 相似度 0.00-100.00
     */
    public static double calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0.0;
        }
        String t1 = text1.trim();
        String t2 = text2.trim();
        if (t1.isEmpty() && t2.isEmpty()) {
            return 100.0;
        }
        if (t1.isEmpty() || t2.isEmpty()) {
            return 0.0;
        }
        Set<String> grams1 = buildBigrams(t1);
        Set<String> grams2 = buildBigrams(t2);
        Set<String> intersection = new HashSet<>(grams1);
        intersection.retainAll(grams2);
        Set<String> union = new HashSet<>(grams1);
        union.addAll(grams2);
        if (union.isEmpty()) {
            return 100.0;
        }
        return Math.round((double) intersection.size() / union.size() * 10000.0) / 100.0;
    }

    private static Set<String> buildBigrams(String text) {
        Set<String> grams = new HashSet<>();
        for (int i = 0; i < text.length() - 1; i++) {
            grams.add(text.substring(i, i + 2));
        }
        return grams;
    }
}
