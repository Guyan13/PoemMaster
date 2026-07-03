package com.poemaster.service.report;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.report.ReportHandleRequest;
import com.poemaster.dto.report.ReportRequest;
import com.poemaster.dto.report.ReportResponse;

public interface ReportService {

    void submitReport(Long reporterId, String targetType, Long targetId, ReportRequest request);

    PageResult<ReportResponse> listReports(String status, String targetType, int page, int size);

    void handleReport(Long reportId, Long handlerId, ReportHandleRequest request);
}
