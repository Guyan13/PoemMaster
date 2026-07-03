package com.poemaster.controller.report;

import com.poemaster.dto.Result;
import com.poemaster.dto.report.ReportRequest;
import com.poemaster.service.report.ReportService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public Result<Void> submitReport(@Valid @RequestBody ReportRequest request) {
        Long reporterId = SecurityUtil.getCurrentUserIdOrThrow();
        reportService.submitReport(reporterId, request.getTargetType(), request.getTargetId(), request);
        return Result.success(null);
    }
}
