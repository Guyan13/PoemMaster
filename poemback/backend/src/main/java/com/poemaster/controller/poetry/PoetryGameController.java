package com.poemaster.controller.poetry;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.*;
import com.poemaster.service.poetry.AiBattleService;
import com.poemaster.service.poetry.GuessPoemService;
import com.poemaster.service.poetry.PoetryCreationService;
import com.poemaster.service.poetry.PoetryGameService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 诗词游戏控制器（核心功能区）。
 * 涵盖飞花令、诗词创作、看图猜诗三大模块。
 */
@RestController
@RequestMapping("/api/v1/poetry-games")
@RequiredArgsConstructor
public class PoetryGameController {

    private final PoetryGameService poetryGameService;
    private final PoetryCreationService poetryCreationService;
    private final GuessPoemService guessPoemService;
    private final AiBattleService aiBattleService;

    // ==================== 飞花令 ====================

    @GetMapping("/flower-command/keyword")
    public Result<String> getKeyword() {
        return Result.success(poetryGameService.getRandomKeyword());
    }

    @PostMapping("/flower-command/submit")
    public Result<FlowerCommandResponse> submitFlowerCommand(
            @Valid @RequestBody FlowerCommandSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryGameService.submitFlowerCommand(userId, request));
    }

    @GetMapping("/flower-command/history")
    public Result<PageResult<FlowerCommandHistoryResponse>> getFlowerHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryGameService.getHistory(userId, page, size));
    }

    @GetMapping("/flower-command/ranking")
    public Result<List<FlowerCommandRankingResponse>> getFlowerRanking() {
        return Result.success(poetryGameService.getRanking());
    }

    // ==================== 诗词创作 ====================

    @GetMapping("/creation/themes")
    public Result<List<String>> getThemes() {
        return Result.success(poetryCreationService.getThemes());
    }

    @PostMapping("/creation")
    public Result<CreationResponse> create(@Valid @RequestBody CreationRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.create(userId, request));
    }

    @GetMapping("/creation/{id}")
    public Result<CreationResponse> getCreation(@PathVariable Long id) {
        return Result.success(poetryCreationService.getById(id));
    }

    @PostMapping("/creation/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        poetryCreationService.publish(userId, id);
        return Result.success(null);
    }

    @PostMapping("/creation/generate")
    public Result<AiCreationGenerateResponse> generateCreation(
            @Valid @RequestBody AiCreationGenerateRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.generateCreation(userId, request));
    }

    @PostMapping("/creation/review")
    public Result<AiReviewResult> reviewCreation(
            @Valid @RequestBody AiCreationReviewRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(poetryCreationService.reviewCreation(userId, request));
    }

    @PostMapping("/creation/{id}/ai-review")
    public Result<Void> triggerAiReview(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        poetryCreationService.triggerAiReview(userId, id);
        return Result.success(null);
    }

    @GetMapping("/creation/rankings")
    public Result<List<CreationRankingResponse>> getCreationRankings() {
        return Result.success(poetryCreationService.getRankings());
    }

    // ==================== 看图猜诗 ====================

    @GetMapping("/guess-poem/questions")
    public Result<List<GuessPoemQuestionResponse>> getQuestions() {
        return Result.success(guessPoemService.getQuestions());
    }

    @GetMapping("/guess-poem/question")
    public Result<GuessPoemQuestionResponse> getQuestion() {
        return Result.success(guessPoemService.getQuestion());
    }

    @PostMapping("/guess-poem/session/start")
    public Result<GuessPoemSessionStartResponse> startSession() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(guessPoemService.startSession(userId));
    }

    @PostMapping("/guess-poem/session/finish")
    public Result<GuessPoemSessionFinishResponse> finishSession(
            @Valid @RequestBody GuessPoemSessionFinishRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(guessPoemService.finishSession(userId, request));
    }

    @PostMapping("/guess-poem/{questionId}/answer")
    public Result<Boolean> submitAnswer(@PathVariable Long questionId,
                                        @Valid @RequestBody GuessPoemAnswerRequest request) {
        return Result.success(guessPoemService.submitAnswer(questionId, request));
    }

    @GetMapping("/guess-poem/wrong-book")
    public Result<List<GuessPoemWrongBookResponse>> getWrongBook() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(guessPoemService.getWrongBook(userId));
    }

    @GetMapping("/guess-poem/history")
    public Result<PageResult<GuessPoemHistoryResponse>> getGuessHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(guessPoemService.getHistory(userId, page, size));
    }

    @PostMapping("/guess-poem/images")
    public Result<GuessPoemImageResponse> generateImages(
            @Valid @RequestBody GuessPoemImageRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(guessPoemService.generateImages(userId, request));
    }

    // ==================== AI 飞花令对战 ====================

    @PostMapping("/flower-command/ai-battle/start")
    public Result<AiBattleResponse> startAiBattle(@Valid @RequestBody AiBattleStartRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(aiBattleService.startBattle(userId, request));
    }

    @GetMapping("/flower-command/ai-battle/{battleId}")
    public Result<AiBattleResponse> getAiBattle(@PathVariable String battleId) {
        return Result.success(aiBattleService.getBattle(battleId));
    }

    @PostMapping("/flower-command/ai-battle/{battleId}/submit")
    public Result<AiBattleActionResponse> submitAiBattleAnswer(
            @PathVariable String battleId,
            @Valid @RequestBody AiBattleSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(aiBattleService.submitPlayerAnswer(userId, battleId, request));
    }

    @PostMapping("/flower-command/ai-battle/{battleId}/ai-turn")
    public Result<AiBattleActionResponse> triggerAiTurn(
            @PathVariable String battleId,
            @RequestBody AiBattleTurnRequest request) {
        return Result.success(aiBattleService.triggerAiTurn(battleId, request.getRound()));
    }

    @GetMapping("/ai/status")
    public Result<AiProviderStatusResponse> getAiStatus() {
        return Result.success(aiBattleService.getAiStatus());
    }
}
