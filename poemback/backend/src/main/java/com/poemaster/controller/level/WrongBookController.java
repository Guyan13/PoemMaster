package com.poemaster.controller.level;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.WrongBookResponse;
import com.poemaster.service.level.WrongBookService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 错题本控制器。
 */
@RestController
@RequestMapping("/api/v1/levels")
@RequiredArgsConstructor
public class WrongBookController {

    private final WrongBookService wrongBookService;

    @GetMapping("/questions/wrong")
    public Result<PageResult<WrongBookResponse>> listWrongBooks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(wrongBookService.listWrongBooks(userId, page, size));
    }

    @DeleteMapping("/questions/wrong/{wrongBookId}")
    public Result<Void> removeWrongBook(@PathVariable Long wrongBookId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        wrongBookService.removeWrongBook(userId, wrongBookId);
        return Result.success(null);
    }
}
