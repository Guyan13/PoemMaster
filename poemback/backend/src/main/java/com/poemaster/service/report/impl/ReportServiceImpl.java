package com.poemaster.service.report.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.report.ReportHandleRequest;
import com.poemaster.dto.report.ReportRequest;
import com.poemaster.dto.report.ReportResponse;
import com.poemaster.entity.report.Report;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.report.ReportMapper;
import com.poemaster.service.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitReport(Long reporterId, String targetType, Long targetId, ReportRequest request) {
        // 幂等：同一用户对同一目标只能有一条待处理举报
        Report exist = reportMapper.selectOne(
                new LambdaQueryWrapper<Report>()
                        .eq(Report::getReporterId, reporterId)
                        .eq(Report::getTargetType, targetType)
                        .eq(Report::getTargetId, targetId)
                        .eq(Report::getStatus, "pending")
                        .eq(Report::getDeleted, 0));
        if (exist != null) {
            throw new BusinessException(409, "您已举报该内容，请等待处理");
        }

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReasonType(request.getReasonType());
        report.setDescription(request.getDescription());
        report.setStatus("pending");
        reportMapper.insert(report);
    }

    @Override
    public PageResult<ReportResponse> listReports(String status, String targetType, int page, int size) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<Report>()
                .orderByDesc(Report::getCreatedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(Report::getStatus, status);
        }
        if (targetType != null && !targetType.isBlank()) {
            wrapper.eq(Report::getTargetType, targetType);
        }

        Page<Report> resultPage = reportMapper.selectPage(new Page<>(page, size), wrapper);
        List<ReportResponse> list = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        return PageResult.of(list, resultPage.getTotal(), page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(Long reportId, Long handlerId, ReportHandleRequest request) {
        Report report = reportMapper.selectById(reportId);
        if (report == null || Integer.valueOf(1).equals(report.getDeleted())) {
            throw new BusinessException(404, "举报记录不存在");
        }
        if (!"pending".equals(report.getStatus()) && !"reviewing".equals(report.getStatus())) {
            throw new BusinessException(409, "该举报已处理完毕");
        }

        report.setStatus(request.getStatus());
        report.setHandlerId(handlerId);
        report.setResult(request.getResult());
        report.setResolvedAt(LocalDateTime.now());
        reportMapper.updateById(report);
    }

    private ReportResponse convertToResponse(Report report) {
        ReportResponse response = new ReportResponse();
        BeanUtils.copyProperties(report, response);
        return response;
    }
}
