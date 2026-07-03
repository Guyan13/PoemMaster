package com.poemaster.controller.admin;

import com.poemaster.dto.Result;
import com.poemaster.dto.admin.AdminQuestionDTO;
import com.poemaster.dto.admin.SeedResult;
import com.poemaster.dto.common.PageResult;
import com.poemaster.service.admin.AdminQuestionService;
import com.poemaster.service.level.impl.QuestionBankSeeder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 — 题库管理控制器。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/questions")
@RequiredArgsConstructor
public class AdminQuestionController {

    private final AdminQuestionService adminQuestionService;
    private final QuestionBankSeeder questionBankSeeder;

    @GetMapping
    public Result<PageResult<AdminQuestionDTO>> listQuestions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) String levelType,
            @RequestParam(required = false) String questionType) {
        if (size > 100) {
            size = 100;
        }
        return Result.success(adminQuestionService.listQuestions(page, size, level, levelType, questionType));
    }

    @GetMapping("/{id}")
    public Result<AdminQuestionDTO> getQuestionDetail(@PathVariable Long id) {
        return Result.success(adminQuestionService.getQuestionDetail(id));
    }

    @PostMapping
    public Result<Void> createQuestion(@RequestBody AdminQuestionDTO dto) {
        adminQuestionService.createQuestion(dto);
        return Result.success(null);
    }

    @PutMapping("/{id}")
    public Result<Void> updateQuestion(@PathVariable Long id, @RequestBody AdminQuestionDTO dto) {
        adminQuestionService.updateQuestion(id, dto);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        adminQuestionService.deleteQuestion(id);
        return Result.success(null);
    }

    @PostMapping("/seed")
    public Result<String> seedQuestions(
            @RequestParam(defaultValue = "professional") String levelType,
            @RequestParam(required = false) Integer level,
            @RequestParam(defaultValue = "20") int countPerLevel) {
        questionBankSeeder.seedAsync(levelType, level, countPerLevel);
        return Result.success("题库生成任务已启动，调用 GET /seed/status 查看进度");
    }

    @GetMapping("/seed/status")
    public Result<SeedResult.SeedStatusResponse> seedStatus() {
        return Result.success(questionBankSeeder.getStatus());
    }
}
