package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.FlowerCommandHistoryResponse;
import com.poemaster.dto.poetry.FlowerCommandRankingResponse;
import com.poemaster.dto.poetry.FlowerCommandResponse;
import com.poemaster.dto.poetry.FlowerCommandSubmitRequest;
import com.poemaster.entity.poetry.FlowerCommand;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.entity.user.User;
import com.poemaster.mapper.poetry.FlowerCommandMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.poetry.PoetryGameService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 诗词游戏服务实现。
 * 飞花令判题：先本地诗词库模糊匹配，P1阶段接入AI兜底。
 */
@Service
@RequiredArgsConstructor
public class PoetryGameServiceImpl implements PoetryGameService {

    private static final List<String> KEYWORDS = List.of(
            "花", "月", "春", "风", "山", "水", "人", "天", "云", "雨",
            "雪", "江", "海", "日", "夜", "酒", "梦", "情", "秋", "归"
    );
    private static final Random RANDOM = new Random();

    private final FlowerCommandMapper flowerCommandMapper;
    private final PoetryMapper poetryMapper;
    private final UserMapper userMapper;

    @Override
    public String getRandomKeyword() {
        return KEYWORDS.get(RANDOM.nextInt(KEYWORDS.size()));
    }

    @Override
    public FlowerCommandResponse submitFlowerCommand(Long userId, FlowerCommandSubmitRequest request) {
        String keyword = request.getKeyword();
        String input = request.getInputPoetry();

        FlowerCommandResponse response = new FlowerCommandResponse();

        // 1. 检查是否包含关键字
        if (!input.contains(keyword)) {
            response.setIsValid(false);
            response.setScore(0);
            saveRecord(userId, keyword, input, false, 0);
            return response;
        }

        // 2. 本地诗词库模糊匹配
        Poetry matched = matchPoetry(input);

        if (matched != null) {
            response.setIsValid(true);
            response.setScore(10);
            response.setMatchedPoetry(buildMatchedPoetry(matched));
        } else {
            // P0阶段：本地库未匹配则判定为无效（P1接入AI兜底）
            response.setIsValid(false);
            response.setScore(0);
        }

        saveRecord(userId, keyword, input, response.getIsValid(), response.getScore());
        return response;
    }

    private Poetry matchPoetry(String input) {
        // 先精确匹配content
        List<Poetry> exact = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .like(Poetry::getContent, input)
                        .eq(Poetry::getDeleted, 0)
                        .last("LIMIT 1"));
        if (!exact.isEmpty()) {
            return exact.get(0);
        }
        // 再匹配title
        List<Poetry> titleMatch = poetryMapper.selectList(
                new LambdaQueryWrapper<Poetry>()
                        .like(Poetry::getTitle, input)
                        .eq(Poetry::getDeleted, 0)
                        .last("LIMIT 1"));
        if (!titleMatch.isEmpty()) {
            return titleMatch.get(0);
        }
        return null;
    }

    private FlowerCommandResponse.MatchedPoetry buildMatchedPoetry(Poetry poetry) {
        FlowerCommandResponse.MatchedPoetry mp = new FlowerCommandResponse.MatchedPoetry();
        mp.setId(poetry.getId());
        mp.setTitle(poetry.getTitle());
        mp.setAuthor(poetry.getAuthor());
        mp.setContent(poetry.getContent());
        return mp;
    }

    private void saveRecord(Long userId, String keyword, String input, Boolean isValid, Integer score) {
        FlowerCommand record = new FlowerCommand();
        record.setUserId(userId);
        record.setKeyword(keyword);
        record.setInputPoetry(input);
        record.setIsValid(isValid);
        record.setScore(score);
        flowerCommandMapper.insert(record);
    }

    @Override
    public PageResult<FlowerCommandHistoryResponse> getHistory(Long userId, int page, int size) {
        Page<FlowerCommand> p = new Page<>(page, size);
        LambdaQueryWrapper<FlowerCommand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowerCommand::getUserId, userId)
               .eq(FlowerCommand::getDeleted, 0)
               .orderByDesc(FlowerCommand::getCreatedAt);
        Page<FlowerCommand> result = flowerCommandMapper.selectPage(p, wrapper);
        List<FlowerCommandHistoryResponse> list = result.getRecords().stream().map(r -> {
            FlowerCommandHistoryResponse resp = new FlowerCommandHistoryResponse();
            resp.setId(r.getId());
            resp.setKeyword(r.getKeyword());
            resp.setContent(r.getInputPoetry());
            resp.setScore(r.getScore());
            resp.setCreatedAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
            return resp;
        }).toList();
        return PageResult.of(list, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    @Override
    public List<FlowerCommandRankingResponse> getRanking() {
        List<Map<String, Object>> rows = flowerCommandMapper.selectRanking();
        List<FlowerCommandRankingResponse> result = new ArrayList<>();
        int rank = 1;
        for (Map<String, Object> row : rows) {
            Long uid = ((Number) row.get("userId")).longValue();
            Integer totalScore = ((Number) row.get("totalScore")).intValue();
            User user = userMapper.selectById(uid);
            FlowerCommandRankingResponse resp = new FlowerCommandRankingResponse();
            resp.setUserId(uid);
            resp.setNickname(user != null ? user.getNickname() : "匿名用户");
            resp.setTotalScore(totalScore);
            resp.setRank(rank++);
            result.add(resp);
        }
        return result;
    }
}
