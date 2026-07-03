package com.poemaster.dto.demo;

import com.poemaster.dto.user.UserResponse;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 新用户演示数据总览。
 */
@Data
public class DemoOverviewResponse {

    private boolean isDemo = true;

    private UserResponse userInfo;

    private List<Map<String, Object>> learningPlans;

    private List<Map<String, Object>> achievements;

    private List<Map<String, Object>> pointLogs;

    private List<Map<String, Object>> creations;

    private List<Map<String, Object>> levelRecords;

    private Map<String, Object> stats;
}
