package com.poemaster.controller.contest;

import com.poemaster.dto.Result;
import com.poemaster.dto.contest.*;
import com.poemaster.entity.contest.ContestFinalAnswer;
import com.poemaster.dto.common.PageResult;
import com.poemaster.service.contest.ContestDuelService;
import com.poemaster.service.contest.ContestFinalService;
import com.poemaster.service.contest.ContestPracticeService;
import com.poemaster.service.contest.ContestService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService contestService;
    private final ContestDuelService contestDuelService;
    private final ContestFinalService contestFinalService;
    private final ContestPracticeService contestPracticeService;

    @GetMapping
    public Result<List<ContestResponse>> listContests(
            @RequestParam(required = false) String stage) {
        return Result.success(contestService.listContests(stage));
    }

    @GetMapping("/{contestId}")
    public Result<ContestResponse> getContest(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(contestService.getContestDetail(contestId, userId));
    }

    @PostMapping("/{contestId}/register")
    public Result<Void> register(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        contestService.register(userId, contestId);
        return Result.success(null);
    }

    @GetMapping("/{contestId}/questions")
    public Result<List<ContestQuestionResponse>> getQuestions(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestService.getQuestions(userId, contestId));
    }

    @PostMapping("/{contestId}/questions/{questionId}/answer")
    public Result<Boolean> submitAnswer(@PathVariable Long contestId,
                                         @PathVariable Long questionId,
                                         @Valid @RequestBody ContestAnswerRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestService.submitAnswer(userId, contestId, questionId, request));
    }

    @GetMapping("/{contestId}/ranking")
    public Result<List<RankingEntry>> getRanking(@PathVariable Long contestId) {
        return Result.success(contestService.getRanking(contestId));
    }

    // ========== 半决赛（飞花令对抗） ==========

    @PostMapping("/{contestId}/duels/generate")
    public Result<Void> generateDuels(@PathVariable Long contestId) {
        contestDuelService.generateDuels(contestId);
        return Result.success(null);
    }

    @GetMapping("/{contestId}/duels/my")
    public Result<ContestDuelResponse> getMyDuel(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestDuelService.getMyDuel(userId, contestId));
    }

    @GetMapping("/{contestId}/duels/{duelId}")
    public Result<ContestDuelResponse> getDuelDetail(@PathVariable Long contestId,
                                                      @PathVariable Long duelId) {
        return Result.success(contestDuelService.getDuelDetail(duelId));
    }

    @PostMapping("/{contestId}/duels/{duelId}/start")
    public Result<Void> startDuel(@PathVariable Long contestId, @PathVariable Long duelId) {
        contestDuelService.startDuel(duelId);
        return Result.success(null);
    }

    @PostMapping("/{contestId}/duels/{duelId}/rounds/{roundNumber}/answer")
    public Result<ContestDuelRoundResponse> submitDuelAnswer(
            @PathVariable Long contestId,
            @PathVariable Long duelId,
            @PathVariable Integer roundNumber,
            @Valid @RequestBody DuelAnswerRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestDuelService.submitAnswer(userId, duelId, roundNumber, request));
    }

    @GetMapping("/{contestId}/duels/{duelId}/rounds")
    public Result<List<ContestDuelRoundResponse>> getDuelRounds(
            @PathVariable Long contestId, @PathVariable Long duelId) {
        return Result.success(contestDuelService.getDuelRounds(duelId));
    }

    // ========== 总决赛 ==========

    @PostMapping("/{contestId}/final/generate")
    public Result<Void> generateFinal(@PathVariable Long contestId) {
        contestFinalService.generateFinal(contestId);
        return Result.success(null);
    }

    @GetMapping("/{contestId}/final/my")
    public Result<ContestFinalResponse> getMyFinal(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestFinalService.getMyFinal(userId, contestId));
    }

    @GetMapping("/{contestId}/final/{finalId}")
    public Result<ContestFinalResponse> getFinalDetail(@PathVariable Long contestId,
                                                        @PathVariable Long finalId) {
        return Result.success(contestFinalService.getFinalDetail(finalId));
    }

    @PostMapping("/{contestId}/final/{finalId}/start")
    public Result<Void> startFinal(@PathVariable Long contestId, @PathVariable Long finalId) {
        contestFinalService.startFinal(finalId);
        return Result.success(null);
    }

    @PostMapping("/{contestId}/final/{finalId}/rounds/{roundNumber}/answer")
    public Result<ContestFinalAnswer> submitFinalAnswer(
            @PathVariable Long contestId,
            @PathVariable Long finalId,
            @PathVariable Integer roundNumber,
            @Valid @RequestBody FinalAnswerRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestFinalService.submitAnswer(userId, finalId, roundNumber, request));
    }

    @PostMapping("/{contestId}/final/{finalId}/creation")
    public Result<Void> submitFinalCreation(
            @PathVariable Long contestId,
            @PathVariable Long finalId,
            @Valid @RequestBody FinalCreationRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        contestFinalService.submitCreation(userId, finalId, request);
        return Result.success(null);
    }

    @GetMapping("/{contestId}/final/{finalId}/ranking")
    public Result<List<RankingEntry>> getFinalRanking(@PathVariable Long contestId,
                                                       @PathVariable Long finalId) {
        return Result.success(contestFinalService.getRanking(finalId));
    }

    @PostMapping("/{contestId}/final/{finalId}/complete")
    public Result<Void> completeFinal(@PathVariable Long contestId, @PathVariable Long finalId) {
        contestFinalService.completeFinal(finalId);
        return Result.success(null);
    }

    @PostMapping("/{contestId}/practice/start")
    public Result<PracticeStartResponse> startPractice(@PathVariable Long contestId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestPracticeService.startPractice(userId, contestId));
    }

    @PostMapping("/practice/submit")
    public Result<Boolean> submitPractice(@Valid @RequestBody PracticeSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestPracticeService.submitAnswer(userId, request));
    }

    @PostMapping("/practice/{practiceId}/finish")
    public Result<PracticeResultResponse> finishPractice(@PathVariable Long practiceId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestPracticeService.finishPractice(userId, practiceId));
    }

    @GetMapping("/practice/{practiceId}/result")
    public Result<PracticeResultResponse> getPracticeResult(@PathVariable Long practiceId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestPracticeService.getResult(userId, practiceId));
    }

    @GetMapping("/practice/history")
    public Result<PageResult<PracticeResultResponse>> getPracticeHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(contestPracticeService.getHistory(userId, page, size));
    }

    @GetMapping("/history")
    public Result<List<ContestResponse>> getContestHistory() {
        return Result.success(contestService.listContests("ended"));
    }

    @GetMapping("/history/{contestId}/winners")
    public Result<List<RankingEntry>> getWinners(@PathVariable Long contestId) {
        return Result.success(contestService.getRanking(contestId));
    }
}
