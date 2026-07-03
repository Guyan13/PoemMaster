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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ReportMapper reportMapper;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void submitReport_success() {
        when(reportMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(reportMapper.insert(any(Report.class))).thenAnswer(inv -> {
            Report r = inv.getArgument(0);
            r.setId(100L);
            return 1;
        });

        ReportRequest request = new ReportRequest();
        request.setReasonType("spam");
        request.setDescription("广告内容");

        assertDoesNotThrow(() -> reportService.submitReport(1L, "post", 10L, request));
        verify(reportMapper).insert(any(Report.class));
    }

    @Test
    void submitReport_duplicatePending_throws409() {
        Report exist = new Report();
        exist.setId(99L);
        when(reportMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        ReportRequest request = new ReportRequest();
        request.setReasonType("spam");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reportService.submitReport(1L, "post", 10L, request));
        assertEquals(409, ex.getCode());
        verify(reportMapper, never()).insert(any());
    }

    @Test
    void listReports_success() {
        Report r1 = new Report();
        r1.setId(1L);
        r1.setStatus("pending");
        r1.setTargetType("post");

        Page<Report> pageResult = new Page<>(1, 20);
        pageResult.setRecords(java.util.List.of(r1));
        pageResult.setTotal(1);

        when(reportMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(pageResult);

        PageResult<ReportResponse> result = reportService.listReports("pending", "post", 1, 20);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals("pending", result.getList().get(0).getStatus());
    }

    @Test
    void handleReport_success() {
        Report report = new Report();
        report.setId(1L);
        report.setStatus("pending");
        report.setDeleted(0);

        when(reportMapper.selectById(1L)).thenReturn(report);

        ReportHandleRequest request = new ReportHandleRequest();
        request.setStatus("resolved");
        request.setResult("内容违规，已处理");

        reportService.handleReport(1L, 99L, request);

        assertEquals("resolved", report.getStatus());
        assertEquals(99L, report.getHandlerId());
        verify(reportMapper).updateById(report);
    }

    @Test
    void handleReport_notFound_throws404() {
        when(reportMapper.selectById(1L)).thenReturn(null);

        ReportHandleRequest request = new ReportHandleRequest();
        request.setStatus("resolved");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reportService.handleReport(1L, 99L, request));
        assertEquals(404, ex.getCode());
    }

    @Test
    void handleReport_alreadyResolved_throws409() {
        Report report = new Report();
        report.setId(1L);
        report.setStatus("resolved");
        report.setDeleted(0);

        when(reportMapper.selectById(1L)).thenReturn(report);

        ReportHandleRequest request = new ReportHandleRequest();
        request.setStatus("rejected");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reportService.handleReport(1L, 99L, request));
        assertEquals(409, ex.getCode());
    }
}
