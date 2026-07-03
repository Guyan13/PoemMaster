package com.poemaster.service.poetry;

import java.util.Map;

public interface PoetryService {

    Map<String, Object> getPoetryList(Map<String, Object> params);

    Map<String, Object> getPoetryDetail(Long id);

    Map<String, Object> searchPoetry(String keyword);

    Map<String, Object> getDailyPoetry();

    Map<String, Object> getRecommendedPoetry();

    Map<String, Object> likePoetry(Long userId, Long poetryId);

    Map<String, Object> unlikePoetry(Long userId, Long poetryId);

    Map<String, Object> getPoetryByDynasty(String dynasty);

    Map<String, Object> getPoetryByTag(String tag);

    Map<String, Object> getRandomPoetry();
}
