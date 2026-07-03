package com.poemaster.controller.report;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.report.ReportHandleRequest;
import com.poemaster.dto.report.ReportResponse;
import com.poemaster.service.report.ReportService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping
    public Result<PageResult<ReportResponse>> listReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String targetType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(reportService.listReports(status, targetType, page, size));
    }

    @PutMapping("/{reportId}/handle")
    public Result<Void> handleReport(
            @PathVariable Long reportId,
            @Valid @RequestBody ReportHandleRequest request) {
        Long handlerId = SecurityUtil.getCurrentUserIdOrThrow();
        reportService.handleReport(reportId, handlerId, request);
        return Result.success(null);
    }
}
