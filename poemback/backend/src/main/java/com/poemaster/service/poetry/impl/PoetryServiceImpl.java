package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.service.poetry.PoetryService;
import com.poemaster.service.user.support.InMemoryUserStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PoetryServiceImpl implements PoetryService {

    private final PoetryMapper poetryMapper;
    private final InMemoryUserStore userStore;

    @Override
    public Map<String, Object> getPoetryList(Map<String, Object> params) {
        String dynasty = String.valueOf(params.getOrDefault("dynasty", ""));
        String tag = String.valueOf(params.getOrDefault("tag", ""));
        LambdaQueryWrapper<Poetry> query = new LambdaQueryWrapper<>();
        query.eq(Poetry::getDeleted, 0);
        
        if (!dynasty.isBlank()) {
            query.eq(Poetry::getDynasty, dynasty.toLowerCase());
        }
        
        if (!tag.isBlank()) {
            query.like(Poetry::getTags, tag);
        }

        Integer page = (Integer) params.getOrDefault("page", 1);
        Integer size = (Integer) params.getOrDefault("size", 10);
        long total = poetryMapper.selectCount(query);
        int start = (page - 1) * size;
        
        List<Poetry> poems = poetryMapper.selectList(query.last("LIMIT " + start + ", " + size));
        List<Map<String, Object>> list = poems.stream().map(this::toPoemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("pages", (int) Math.ceil((double) total / size));
        return result;
    }

    @Override
    public Map<String, Object> getPoetryDetail(Long id) {
        Poetry poem = poetryMapper.selectById(id);
        if (poem == null || poem.getDeleted() != 0) {
            throw new IllegalArgumentException("诗词不存在");
        }
        return toDetailMap(poem);
    }

    @Override
    public Map<String, Object> searchPoetry(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getPoetryList(Map.of());
        }
        
        LambdaQueryWrapper<Poetry> query = new LambdaQueryWrapper<>();
        query.eq(Poetry::getDeleted, 0)
            .and(q -> q.like(Poetry::getTitle, keyword)
                .or().like(Poetry::getAuthor, keyword)
                .or().like(Poetry::getContent, keyword)
                .or().like(Poetry::getTags, keyword));

        List<Poetry> poems = poetryMapper.selectList(query);
        List<Map<String, Object>> list = poems.stream().map(this::toPoemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", list.size());
        return result;
    }

    @Override
    public Map<String, Object> getDailyPoetry() {
        long count = poetryMapper.selectCount(new LambdaQueryWrapper<>());
        if (count == 0) {
            Map<String, Object> empty = new LinkedHashMap<>();
            empty.put("content", "床前明月光，疑是地上霜");
            empty.put("author", "李白");
            empty.put("title", "静夜思");
            empty.put("dynasty", "唐代");
            empty.put("date", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
            return empty;
        }
        
        int dayOfYear = LocalDate.now().getDayOfYear();
        List<Poetry> allPoems = poetryMapper.selectList(new LambdaQueryWrapper<>());
        Poetry poem = allPoems.get(dayOfYear % allPoems.size());
        
        Map<String, Object> result = toDetailMap(poem);
        result.put("date", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        result.put("reason", "今日推荐：品味经典诗词之美");
        return result;
    }

    @Override
    public Map<String, Object> getRecommendedPoetry() {
        List<Poetry> poems = poetryMapper.selectList(new LambdaQueryWrapper<Poetry>().eq(Poetry::getDeleted, 0).last("ORDER BY RANDOM() LIMIT 5"));
        List<Map<String, Object>> list = poems.stream().map(this::toPoemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        return result;
    }

    @Override
    public Map<String, Object> likePoetry(Long userId, Long poetryId) {
        userStore.recordLike(userId, poetryId);
        return Map.of("liked", true, "likes", 100 + ThreadLocalRandom.current().nextInt(50));
    }

    @Override
    public Map<String, Object> unlikePoetry(Long userId, Long poetryId) {
        userStore.removeLike(userId, poetryId);
        return Map.of("liked", false, "likes", 99 + ThreadLocalRandom.current().nextInt(50));
    }

    @Override
    public Map<String, Object> getPoetryByDynasty(String dynasty) {
        LambdaQueryWrapper<Poetry> query = new LambdaQueryWrapper<>();
        query.eq(Poetry::getDeleted, 0).eq(Poetry::getDynasty, dynasty.toLowerCase());
        
        List<Poetry> poems = poetryMapper.selectList(query);
        List<Map<String, Object>> list = poems.stream().map(this::toPoemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dynasty", dynasty);
        result.put("list", list);
        result.put("total", list.size());
        return result;
    }

    @Override
    public Map<String, Object> getPoetryByTag(String tag) {
        LambdaQueryWrapper<Poetry> query = new LambdaQueryWrapper<>();
        query.eq(Poetry::getDeleted, 0).like(Poetry::getTags, tag);
        
        List<Poetry> poems = poetryMapper.selectList(query);
        List<Map<String, Object>> list = poems.stream().map(this::toPoemMap).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tag", tag);
        result.put("list", list);
        result.put("total", list.size());
        return result;
    }

    @Override
    public Map<String, Object> getRandomPoetry() {
        List<Poetry> poems = poetryMapper.selectList(new LambdaQueryWrapper<Poetry>().eq(Poetry::getDeleted, 0).last("ORDER BY RANDOM() LIMIT 1"));
        if (poems.isEmpty()) {
            throw new IllegalStateException("诗词库为空");
        }
        return toDetailMap(poems.get(0));
    }

    private Map<String, Object> toPoemMap(Poetry poem) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", poem.getId());
        map.put("title", poem.getTitle());
        map.put("author", poem.getAuthor());
        map.put("dynasty", poem.getDynasty());
        map.put("tags", parseTags(poem.getTags()));
        map.put("content", poem.getContent());
        return map;
    }

    private Map<String, Object> toDetailMap(Poetry poem) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", poem.getId());
        map.put("title", poem.getTitle());
        map.put("author", poem.getAuthor());
        map.put("dynasty", poem.getDynasty());
        map.put("tags", parseTags(poem.getTags()));
        map.put("content", poem.getContent());
        map.put("summary", poem.getAppreciation());
        map.put("likes", 80 + ThreadLocalRandom.current().nextInt(100));
        map.put("collections", 30 + ThreadLocalRandom.current().nextInt(50));
        map.put("readCount", 200 + ThreadLocalRandom.current().nextInt(300));
        return map;
    }

    private List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return new ArrayList<>();
        }
        return List.of(tags.split(","));
    }
}
