package com.poemaster.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CacheKeyBuilderTest {

    @Test
    void user_returnsCorrectKey() {
        assertEquals("user:42", CacheKeyBuilder.user(42L));
    }

    @Test
    void poetry_returnsCorrectKey() {
        assertEquals("poetry:7", CacheKeyBuilder.poetry(7L));
    }

    @Test
    void ranking_returnsCorrectKey() {
        assertEquals("ranking:international", CacheKeyBuilder.ranking("international"));
    }

    @Test
    void search_returnsCorrectKey() {
        assertEquals("search:李白", CacheKeyBuilder.search("李白"));
    }

    @Test
    void shopItems_returnsCorrectKey() {
        assertEquals("shop:items", CacheKeyBuilder.shopItems());
    }

    @Test
    void banner_returnsCorrectKey() {
        assertEquals("banner:home", CacheKeyBuilder.banner("home"));
    }

    @Test
    void recommend_returnsCorrectKey() {
        assertEquals("recommend:2026-06-10", CacheKeyBuilder.recommend("2026-06-10"));
    }

    @Test
    void examQuestions_returnsCorrectKey() {
        assertEquals("level:exam:99:questions", CacheKeyBuilder.examQuestions(99L));
    }

    @Test
    void examUser_returnsCorrectKey() {
        assertEquals("level:exam:99:user", CacheKeyBuilder.examUser(99L));
    }

    @Test
    void withPrefix_returnsCorrectKey() {
        assertEquals("prefix:key", CacheKeyBuilder.withPrefix("prefix", "key"));
    }

    @Test
    void isNullValue_matchesPlaceholder() {
        assertTrue(CacheKeyBuilder.isNullValue(CacheKeyBuilder.NULL_VALUE));
    }

    @Test
    void isNullValue_doesNotMatchOther() {
        assertFalse(CacheKeyBuilder.isNullValue("other"));
    }
}
