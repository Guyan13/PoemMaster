package com.poemaster.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextSimilarityUtilTest {

    @Test
    void identicalTexts_return100() {
        double sim = TextSimilarityUtil.calculateSimilarity("床前明月光", "床前明月光");
        assertEquals(100.0, sim, 0.01);
    }

    @Test
    void completelyDifferentTexts_returnLow() {
        double sim = TextSimilarityUtil.calculateSimilarity("床前明月光", "白日依山尽");
        assertTrue(sim < 50.0, "完全不同的文本相似度应低于50%");
    }

    @Test
    void partiallyDifferentTexts_returnMidRange() {
        double sim = TextSimilarityUtil.calculateSimilarity(
                "床前明月光，疑是地上霜",
                "床前明月光，疑似地上霜");
        assertTrue(sim > 50.0 && sim < 100.0, "部分差异文本相似度应在50%-100%之间");
    }

    @Test
    void nullInput_returns0() {
        assertEquals(0.0, TextSimilarityUtil.calculateSimilarity(null, "text"), 0.01);
        assertEquals(0.0, TextSimilarityUtil.calculateSimilarity("text", null), 0.01);
    }

    @Test
    void emptyInput_returns0() {
        assertEquals(0.0, TextSimilarityUtil.calculateSimilarity("", "text"), 0.01);
    }

    @Test
    void bothEmpty_returns100() {
        assertEquals(100.0, TextSimilarityUtil.calculateSimilarity("", ""), 0.01);
    }

    @Test
    void differenceAbove30Percent_allowed() {
        String original = "这是一段非常长的原始文本内容，用于测试相似度检测逻辑";
        String revised = "这是另一段完全不同的文本，结构和用词都发生了很大变化";
        double sim = TextSimilarityUtil.calculateSimilarity(original, revised);
        assertTrue(sim < 70.0, "差异应大于30%，即相似度应低于70%");
    }
}
