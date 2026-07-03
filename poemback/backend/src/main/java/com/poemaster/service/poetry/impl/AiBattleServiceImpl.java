package com.poemaster.service.poetry.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.poemaster.config.AiProperties;
import com.poemaster.dto.poetry.AiBattleActionResponse;
import com.poemaster.dto.poetry.AiBattleResponse;
import com.poemaster.dto.poetry.AiBattleStartRequest;
import com.poemaster.dto.poetry.AiBattleSubmitRequest;
import com.poemaster.dto.poetry.AiProviderStatusResponse;
import com.poemaster.exception.BusinessException;
import com.poemaster.service.poetry.AiBattleService;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.util.RedisCacheHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AiBattleServiceImpl implements AiBattleService {

    private static final String BATTLE_KEY_PREFIX = "poem:game:ai-battle:";
    private static final int BATTLE_TTL_HOURS = 2;
    private static final int TOTAL_ROUNDS = 5;
    private static final int DEFAULT_LEVEL = 5;
    private static final int SCORE_VALID = 10;
    private static final int SCORE_MISS = -3;
    private static final int SCORE_DUPLICATE = -5;
    private static final int AI_TOKENS = 180;
    private static final double AI_TEMPERATURE = 0.72;
    private static final List<String> KEYWORDS = List.of("花", "月", "春", "山", "水", "风", "雨", "雪");

    private final RedisCacheHelper redisCacheHelper;
    private final AiProperties aiProperties;
    private final AiProviderClient aiProviderClient;

    @Override
    public AiBattleResponse startBattle(Long userId, AiBattleStartRequest request) {
        Map<String, Object> battle = new LinkedHashMap<>();
        String battleId = UUID.randomUUID().toString();
        battle.put("battleId", battleId);
        battle.put("userId", userId);
        battle.put("keyword", normalizeKeyword(request.getKeyword()));
        battle.put("difficulty", firstNonBlank(request.getDifficulty(), "normal"));
        battle.put("status", "playing");
        battle.put("currentRound", 1);
        battle.put("totalRounds", TOTAL_ROUNDS);
        battle.put("playerScore", 0);
        battle.put("aiScore", 0);
        battle.put("rounds", new ArrayList<Map<String, Object>>());
        battle.put("usedLines", new ArrayList<String>());
        saveBattle(battleId, battle);
        return toResponse(battle);
    }

    @Override
    public AiBattleResponse getBattle(String battleId) {
        return toResponse(getBattleData(battleId));
    }

    @Override
    public AiBattleActionResponse submitPlayerAnswer(Long userId, String battleId, AiBattleSubmitRequest request) {
        Map<String, Object> battle = getBattleData(battleId);
        Long storedUserId = ((Number) battle.get("userId")).longValue();
        if (!storedUserId.equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }

        AiBattleActionResponse.BattleScoreResult submitScore = scoreLine(battle, request.getContent());
        Map<String, Object> round = newRound(battle, request.getRound());
        round.put("playerAnswer", submitScore.getContent());
        round.put("playerValid", submitScore.getIsValid());
        round.put("playerScore", submitScore.getScore());
        addScore(battle, "playerScore", submitScore.getScore());
        markUsedLine(battle, submitScore);
        addRound(battle, round);
        saveBattle(battleId, battle);
        return actionResponse(battle, submitScore, null);
    }

    @Override
    public AiBattleActionResponse triggerAiTurn(String battleId, Integer round) {
        Map<String, Object> battle = getBattleData(battleId);
        String aiAnswer = generateAiPoem((String) battle.get("keyword"), usedLines(battle));
        AiBattleActionResponse.BattleScoreResult aiScore = scoreLine(battle, aiAnswer);
        Map<String, Object> roundRecord = newRound(battle, round);
        roundRecord.put("aiAnswer", aiScore.getContent());
        roundRecord.put("aiValid", aiScore.getIsValid());
        roundRecord.put("aiScore", aiScore.getScore());
        roundRecord.put("aiMeta", aiProviderClient.textMeta());
        addScore(battle, "aiScore", aiScore.getScore());
        markUsedLine(battle, aiScore);
        addRound(battle, roundRecord);
        advanceRound(battle);
        saveBattle(battleId, battle);
        return actionResponse(battle, null, aiScore);
    }

    @Override
    public AiProviderStatusResponse getAiStatus() {
        AiProviderStatusResponse response = new AiProviderStatusResponse();
        response.setConfigured(aiProperties.isEnabled()
                && aiProperties.getApiKey() != null
                && !aiProperties.getApiKey().isBlank());
        response.setDisabled(!aiProperties.isEnabled());
        response.setModel(aiProperties.getModel());
        response.setProvider("chat-completions");
        response.setImageConfigured(aiProperties.getImage() != null
                && aiProperties.getImage().isEnabled()
                && !firstNonBlank(aiProperties.getImage().getApiKey(), aiProperties.getApiKey()).isBlank());
        response.setImageModel(aiProperties.getImage() == null ? null : aiProperties.getImage().getModel());
        response.setImageProvider("dashscope-image");
        return response;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getBattleData(String battleId) {
        Map<String, Object> battle = redisCacheHelper.getObject(BATTLE_KEY_PREFIX + battleId, Map.class);
        if (battle == null) {
            throw new BusinessException(404, "对战不存在或已过期");
        }
        return battle;
    }

    private void saveBattle(String battleId, Map<String, Object> battle) {
        redisCacheHelper.setObject(BATTLE_KEY_PREFIX + battleId, battle, BATTLE_TTL_HOURS, TimeUnit.HOURS);
    }

    private String generateAiPoem(String keyword, List<String> usedLines) {
        String system = "你是参加飞花令的中文古诗词对手，必须只给一句包含指定关键字的诗句。";
        String user = String.join("\n", List.of(
                "关键字：" + keyword,
                "已经出现过的句子：" + String.join(" / ", usedLines),
                "只返回 JSON：{\"line\":\"一句包含关键字的诗句\"}。"));
        JsonNode data = aiProviderClient.completeJson(system, user, AI_TEMPERATURE, AI_TOKENS);
        String line = aiProviderClient.text(data, "line", "content", "poem");
        if (line.isBlank()) {
            throw new BusinessException(502, "AI 未返回可用飞花令诗句");
        }
        return line;
    }

    private AiBattleActionResponse.BattleScoreResult scoreLine(Map<String, Object> battle, String content) {
        String text = firstNonBlank(content);
        if (text.isBlank()) {
            return scoreResult(false, SCORE_MISS, false, "");
        }
        boolean duplicate = usedLines(battle).contains(text);
        boolean valid = text.contains((String) battle.get("keyword")) && !duplicate;
        int score = valid ? SCORE_VALID : duplicate ? SCORE_DUPLICATE : SCORE_MISS;
        return scoreResult(valid, score, duplicate, text);
    }

    private AiBattleActionResponse.BattleScoreResult scoreResult(
            boolean valid, int score, boolean duplicate, String content) {
        AiBattleActionResponse.BattleScoreResult result = new AiBattleActionResponse.BattleScoreResult();
        result.setIsValid(valid);
        result.setScore(score);
        result.setDuplicate(duplicate);
        result.setContent(content);
        return result;
    }

    private void addRound(Map<String, Object> battle, Map<String, Object> round) {
        rounds(battle).add(round);
    }

    private Map<String, Object> newRound(Map<String, Object> battle, Integer round) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("round", round == null ? battle.get("currentRound") : round);
        item.put("createdAt", System.currentTimeMillis());
        return item;
    }

    private void addScore(Map<String, Object> battle, String key, int score) {
        battle.put(key, ((Number) battle.get(key)).intValue() + score);
    }

    private void advanceRound(Map<String, Object> battle) {
        int currentRound = ((Number) battle.get("currentRound")).intValue();
        if (currentRound < TOTAL_ROUNDS) {
            battle.put("currentRound", currentRound + 1);
        } else {
            battle.put("status", "finished");
        }
    }

    private void markUsedLine(Map<String, Object> battle, AiBattleActionResponse.BattleScoreResult score) {
        if (Boolean.TRUE.equals(score.getIsValid())) {
            usedLines(battle).add(score.getContent());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> rounds(Map<String, Object> battle) {
        if (!battle.containsKey("rounds") || battle.get("rounds") == null) {
            battle.put("rounds", new ArrayList<Map<String, Object>>());
        }
        return (List<Map<String, Object>>) battle.get("rounds");
    }

    @SuppressWarnings("unchecked")
    private List<String> usedLines(Map<String, Object> battle) {
        if (!battle.containsKey("usedLines") || battle.get("usedLines") == null) {
            battle.put("usedLines", new ArrayList<String>());
        }
        return (List<String>) battle.get("usedLines");
    }

    private AiBattleActionResponse actionResponse(Map<String, Object> battle,
                                                  AiBattleActionResponse.BattleScoreResult submit,
                                                  AiBattleActionResponse.BattleScoreResult ai) {
        AiBattleActionResponse response = new AiBattleActionResponse();
        AiBattleResponse room = toResponse(battle);
        copyState(room, response);
        response.setRoom(room);
        response.setSubmitResult(submit);
        response.setAiResult(ai);
        return response;
    }

    private void copyState(AiBattleResponse room, AiBattleActionResponse response) {
        response.setBattleId(room.getBattleId());
        response.setRoomId(room.getRoomId());
        response.setKeyword(room.getKeyword());
        response.setStatus(room.getStatus());
        response.setPhase(room.getPhase());
        response.setCurrentRound(room.getCurrentRound());
        response.setTotalRounds(room.getTotalRounds());
        response.setPlayerScore(room.getPlayerScore());
        response.setAiScore(room.getAiScore());
        response.setRounds(room.getRounds());
        response.setPlayers(room.getPlayers());
        response.setMessages(room.getMessages());
    }

    private AiBattleResponse toResponse(Map<String, Object> battle) {
        AiBattleResponse response = new AiBattleResponse();
        response.setBattleId((String) battle.get("battleId"));
        response.setRoomId((String) battle.get("battleId"));
        response.setKeyword((String) battle.get("keyword"));
        response.setStatus((String) battle.get("status"));
        response.setPhase("finished".equals(battle.get("status")) ? "result" : "battle");
        response.setCurrentRound(((Number) battle.get("currentRound")).intValue());
        response.setTotalRounds(((Number) battle.get("totalRounds")).intValue());
        response.setPlayerScore(((Number) battle.get("playerScore")).intValue());
        response.setAiScore(((Number) battle.get("aiScore")).intValue());
        response.setRounds(toRoundRecords(battle));
        response.setPlayers(toPlayers(battle));
        response.setMessages(toMessages(battle));
        return response;
    }

    private List<AiBattleResponse.Player> toPlayers(Map<String, Object> battle) {
        AiBattleResponse.Player me = player("me", "我", "我", ((Number) battle.get("playerScore")).intValue());
        AiBattleResponse.Player ai = player("ai", "AI", "AI诗友", ((Number) battle.get("aiScore")).intValue());
        return List.of(me, ai);
    }

    private AiBattleResponse.Player player(String id, String avatar, String nickname, int score) {
        AiBattleResponse.Player player = new AiBattleResponse.Player();
        player.setId(id);
        player.setAvatar(avatar);
        player.setNickname(nickname);
        player.setLevel(DEFAULT_LEVEL);
        player.setRegion("云端");
        player.setReady(true);
        player.setScore(score);
        player.setEliminated(false);
        return player;
    }

    private List<AiBattleResponse.RoundRecord> toRoundRecords(Map<String, Object> battle) {
        return rounds(battle).stream().map(item -> {
            AiBattleResponse.RoundRecord record = new AiBattleResponse.RoundRecord();
            record.setRound(((Number) item.get("round")).intValue());
            record.setPlayerAnswer((String) item.get("playerAnswer"));
            record.setAiAnswer((String) item.get("aiAnswer"));
            record.setPlayerValid((Boolean) item.get("playerValid"));
            record.setAiValid((Boolean) item.get("aiValid"));
            return record;
        }).toList();
    }

    private List<AiBattleResponse.Message> toMessages(Map<String, Object> battle) {
        List<AiBattleResponse.Message> messages = new ArrayList<>();
        messages.add(message("系统", "system", "AI 飞花令已接入真实大模型，关键词「" + battle.get("keyword") + "」。",
                0, null));
        for (Map<String, Object> round : rounds(battle)) {
            if (round.get("playerAnswer") != null) {
                messages.add(message("我", "player", (String) round.get("playerAnswer"), score(round, "playerScore"), null));
            }
            if (round.get("aiAnswer") != null) {
                messages.add(message("AI诗友", "player", (String) round.get("aiAnswer"), score(round, "aiScore"),
                        aiProviderClient.textMeta()));
            }
        }
        return messages;
    }

    private AiBattleResponse.Message message(String player, String type, String content, int score, Map<String, Object> meta) {
        AiBattleResponse.Message message = new AiBattleResponse.Message();
        message.setPlayer(player);
        message.setType(type);
        message.setContent(content);
        message.setScore(score);
        message.setDuplicate(false);
        message.setAiMeta(meta);
        message.setCreatedAt(System.currentTimeMillis());
        return message;
    }

    private int score(Map<String, Object> item, String key) {
        Object value = item.get(key);
        return value instanceof Number number ? number.intValue() : 0;
    }

    private String normalizeKeyword(String keyword) {
        String text = firstNonBlank(keyword);
        if (text.isBlank()) {
            return KEYWORDS.get(new Random().nextInt(KEYWORDS.size()));
        }
        return text.substring(0, text.offsetByCodePoints(0, 1));
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

}
