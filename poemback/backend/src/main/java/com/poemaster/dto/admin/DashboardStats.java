package com.poemaster.dto.admin;

import lombok.Data;

@Data
public class DashboardStats {

    private Long totalUsers;
    private Long todayNewUsers;
    private Long totalPosts;
    private Long totalCreations;
    private Long totalContests;
    private Long totalDuels;
    private Long pendingReviews;
    private Long approvedReviews;
    private Long rejectedReviews;
}
