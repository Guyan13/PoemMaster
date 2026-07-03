package com.poemaster.controller.review;

import com.poemaster.dto.Result;
import com.poemaster.dto.review.ResubmitRequest;
import com.poemaster.enums.ContentType;
import com.poemaster.service.review.ContentReviewService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端内容审核Controller。
 */
@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ContentReviewController {

    private final ContentReviewService contentReviewService;

    @PostMapping("/resubmit")
    public Result<Void> resubmit(@Valid @RequestBody ResubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        ContentType contentType = contentReviewService.parseContentType(request.getTargetType());
        Long targetId = Long.valueOf(request.getTargetId());
        contentReviewService.resubmit(contentType, targetId, userId, request.getNewContent());
        return Result.success(null);
    }
}
