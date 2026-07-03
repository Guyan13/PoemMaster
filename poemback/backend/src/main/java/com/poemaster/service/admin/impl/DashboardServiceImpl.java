package com.poemaster.service.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.admin.DashboardStats;
import com.poemaster.dto.admin.TrendData;
import com.poemaster.entity.contest.ContestDuel;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.entity.interaction.Post;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.entity.user.User;
import com.poemaster.enums.ContentStatus;
import com.poemaster.mapper.contest.ContestDuelMapper;
import com.poemaster.mapper.contest.ContestMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.mapper.interaction.CommentMapper;
import com.poemaster.mapper.interaction.PostMapper;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.admin.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PoetryCreationMapper poetryCreationMapper;
    private final ContestMapper contestMapper;
    private final ContestRegistrationMapper registrationMapper;
    private final ContestDuelMapper duelMapper;

    @Override
    public DashboardStats getOverview() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0)));
        stats.setTodayNewUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0)
                .apply("DATE(created_at) = {0}", LocalDate.now().toString())));
        stats.setTotalPosts(postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)));
        stats.setTotalCreations(poetryCreationMapper.selectCount(
                new LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getDeleted, 0)));
        stats.setTotalContests(contestMapper.selectCount(null));
        stats.setTotalDuels(duelMapper.selectCount(new LambdaQueryWrapper<ContestDuel>()
                .eq(ContestDuel::getDeleted, 0)));
        stats.setPendingReviews(countPendingReviews());
        stats.setApprovedReviews(countApprovedReviews());
        stats.setRejectedReviews(countRejectedReviews());
        return stats;
    }

    private Long countPendingReviews() {
        long postPending = postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)
                .eq(Post::getStatus, ContentStatus.SUBMITTED.getCode()));
        long creationPending = poetryCreationMapper.selectCount(
                new LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getDeleted, 0)
                        .eq(PoetryCreation::getStatus, ContentStatus.SUBMITTED.getCode()));
        return postPending + creationPending;
    }

    private Long countApprovedReviews() {
        long postApproved = postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)
                .eq(Post::getStatus, ContentStatus.APPROVED.getCode()));
        long creationApproved = poetryCreationMapper.selectCount(
                new LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getDeleted, 0)
                        .eq(PoetryCreation::getStatus, ContentStatus.APPROVED.getCode()));
        return postApproved + creationApproved;
    }

    private Long countRejectedReviews() {
        long postRejected = postMapper.selectCount(new LambdaQueryWrapper<Post>()
                .eq(Post::getDeleted, 0)
                .eq(Post::getStatus, ContentStatus.REJECTED.getCode()));
        long creationRejected = poetryCreationMapper.selectCount(
                new LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getDeleted, 0)
                        .eq(PoetryCreation::getStatus, ContentStatus.REJECTED.getCode()));
        return postRejected + creationRejected;
    }

    @Override
    public List<TrendData> getUserGrowthTrend(int days) {
        return buildTrend(days, date -> userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDeleted, 0)
                        .apply("DATE(created_at) = {0}", date.toString())));
    }

    @Override
    public List<TrendData> getPostTrend(int days) {
        return buildTrend(days, date -> postMapper.selectCount(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getDeleted, 0)
                        .apply("DATE(created_at) = {0}", date.toString())));
    }

    @Override
    public List<TrendData> getContestTrend(int days) {
        return buildTrend(days, date -> registrationMapper.selectCount(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getDeleted, 0)
                        .apply("DATE(created_at) = {0}", date.toString())));
    }

    private List<TrendData> buildTrend(int days, java.util.function.Function<LocalDate, Long> counter) {
        List<TrendData> trend = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            trend.add(new TrendData(date.toString(), counter.apply(date)));
        }
        return trend;
    }
}
