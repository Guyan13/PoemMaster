package com.poemaster.controller.feedback;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.feedback.FeedbackResponse;
import com.poemaster.service.feedback.FeedbackService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    public Result<Void> submitFeedback(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        String content = String.valueOf(body.getOrDefault("content", ""));
        feedbackService.submitFeedback(userId, content);
        return Result.success(null);
    }

    @GetMapping
    public Result<IPage<FeedbackResponse>> listMyFeedback(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(feedbackService.listMyFeedback(userId, page, size));
    }

    @GetMapping("/{feedbackId}")
    public Result<FeedbackResponse> getFeedbackDetail(@PathVariable Long feedbackId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(feedbackService.getFeedbackDetail(userId, feedbackId));
    }

    @GetMapping("/faq")
    public Result<List<Map<String, String>>> getFAQ() {
        return Result.success(List.of(
            Map.of("q", "如何报名参加诗词大会？", "a", "进入「选拔」页面，完成实名核验后点击报名参赛即可。"),
            Map.of("q", "积分如何获取？", "a", "完成每日任务、通过过级考试、参与飞花令对战均可获得积分。"),
            Map.of("q", "免票核验需要什么条件？", "a", "在合作景区完成指定诗词背诵和问答任务后，即可生成免票凭证。"),
            Map.of("q", "过级考试怎么参加？", "a", "进入「过级」页面，选择对应等级后开始考试，通过后自动升级。"),
            Map.of("q", "如何更换绑定手机号？", "a", "进入「个人中心」→「设置」→「绑定手机号」进行更换。")
        ));
    }

    @GetMapping("/contact")
    public Result<Map<String, String>> getServiceContact() {
        return Result.success(Map.of(
            "email", "service@shidaren.app",
            "phone", "400-888-6688",
            "workHours", "工作日 9:00-18:00",
            "wechat", "shidaren_kefu"
        ));
    }
}
