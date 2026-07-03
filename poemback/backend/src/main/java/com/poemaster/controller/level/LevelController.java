package com.poemaster.controller.level;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.*;
import com.poemaster.entity.level.LevelExam;
import com.poemaster.service.level.LevelService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 诗词过级控制器。
 */
@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
public class LevelController {

    private final LevelService levelService;

    @GetMapping("/profile")
    public Result<LevelProfileResponse> getProfile() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getProfile(userId));
    }

    @PostMapping("/exams/start")
    public Result<ExamStartResponse> startExam(@RequestParam Integer level,
                                                @RequestParam String levelType) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.startExam(userId, level, levelType));
    }

    @PostMapping("/exams/{examId}/submit")
    public Result<ExamResultResponse> submitExam(@PathVariable Long examId,
                                                  @Valid @RequestBody ExamSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.submitExam(userId, examId, request));
    }

    @GetMapping("/exams")
    public Result<PageResult<LevelExam>> getExamList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getExamList(userId, page, size));
    }

    @GetMapping("/exams/{examId}/questions")
    public Result<List<ExamQuestionResponse>> getExamQuestions(@PathVariable Long examId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getExamQuestions(userId, examId));
    }

    @GetMapping("/exams/{examId}/result")
    public Result<ExamResultResponse> getExamResult(@PathVariable Long examId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getExamResult(userId, examId));
    }

    @PostMapping("/exams/{examId}/cancel")
    public Result<Void> cancelExam(@PathVariable Long examId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        levelService.cancelExam(userId, examId);
        return Result.success(null);
    }

    @GetMapping("/modules")
    public Result<List<Map<String, Object>>> getModules() {
        return Result.success(levelService.getModules());
    }

    @GetMapping("/textbooks")
    public Result<List<LevelTextbookResponse>> getTextbooks() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getTextbooks(userId));
    }

    @GetMapping("/progress")
    public Result<Map<String, Object>> getProgress() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(levelService.getProgress(userId));
    }
}
