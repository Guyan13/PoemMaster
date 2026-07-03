package com.poemaster.service.admin;

import com.poemaster.dto.admin.DashboardStats;
import com.poemaster.dto.admin.TrendData;

import java.util.List;

public interface DashboardService {

    DashboardStats getOverview();

    List<TrendData> getUserGrowthTrend(int days);

    List<TrendData> getPostTrend(int days);

    List<TrendData> getContestTrend(int days);
}
