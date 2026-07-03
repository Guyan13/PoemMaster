package com.poemaster.service.demo.impl;

import com.poemaster.dto.demo.DemoOverviewResponse;
import com.poemaster.dto.poetry.CreationRankingResponse;
import com.poemaster.dto.poetry.FlowerCommandHistoryResponse;
import com.poemaster.dto.poetry.FlowerCommandRankingResponse;
import com.poemaster.dto.user.UserResponse;
import com.poemaster.service.demo.DemoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 演示数据服务实现。
 * <p>所有数据均为硬编码，仅用于新用户首次进入时的界面填充，避免空状态。
 */
@Service
public class DemoServiceImpl implements DemoService {

    @Override
    public DemoOverviewResponse getOverview() {
        DemoOverviewResponse response = new DemoOverviewResponse();
        response.setDemo(true);
        response.setUserInfo(buildUserInfo());
        response.setLearningPlans(buildLearningPlans());
        response.setAchievements(buildAchievements());
        response.setPointLogs(buildPointLogs());
        response.setCreations(buildCreations());
        response.setLevelRecords(buildLevelRecords());
        response.setStats(buildStats());
        return response;
    }

    private UserResponse buildUserInfo() {
        UserResponse user = new UserResponse();
        user.setId(0L);
        user.setUsername("demo_user");
        user.setNickname("诗词小达人");
        user.setAvatarUrl("");
        user.setGender(0);
        user.setLevel(1);
        user.setLevelType("professional");
        user.setTotalPoints(120);
        return user;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildLearningPlans() {
        return List.of(
                Map.of("id", 1L, "title", "每日背诵《春晓》", "progress", 60, "total", 100, "status", "in_progress"),
                Map.of("id", 2L, "title", "学习唐诗三百首", "progress", 15, "total", 300, "status", "in_progress"),
                Map.of("id", 3L, "title", "完成初级过级考试", "progress", 0, "total", 1, "status", "pending")
        );
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildAchievements() {
        Map<String, Object> a1 = new java.util.HashMap<>();
        a1.put("id", 1L);
        a1.put("name", "初出茅庐");
        a1.put("description", "完成首次登录");
        a1.put("iconUrl", "");
        a1.put("achievedAt", "2026-06-01T10:00:00");
        Map<String, Object> a2 = new java.util.HashMap<>();
        a2.put("id", 2L);
        a2.put("name", "诗词小达人");
        a2.put("description", "累计背诵10首诗");
        a2.put("iconUrl", "");
        a2.put("achievedAt", "2026-06-02T14:30:00");
        Map<String, Object> a3 = new java.util.HashMap<>();
        a3.put("id", 3L);
        a3.put("name", "过级新秀");
        a3.put("description", "通过专业一级考试");
        a3.put("iconUrl", "");
        a3.put("achievedAt", null);
        return List.of(a1, a2, a3);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildPointLogs() {
        return List.of(
                Map.of("id", 1L, "action", "每日签到", "points", 10, "createdAt", "2026-06-10T08:00:00"),
                Map.of("id", 2L, "action", "完成练习", "points", 20, "createdAt", "2026-06-10T09:30:00"),
                Map.of("id", 3L, "action", "分享创作", "points", 30, "createdAt", "2026-06-09T20:00:00")
        );
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildCreations() {
        return List.of(
                Map.of("id", 1L, "title", "夏日闲吟", "content", "蝉鸣高树 Summer长，荷风送香气满堂。", "author", "诗词小达人", "aiScore", 85, "likes", 12),
                Map.of("id", 2L, "title", "秋思", "content", "落叶纷飞秋意浓，远山如黛暮云重。", "author", "诗词小达人", "aiScore", 78, "likes", 8)
        );
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildLevelRecords() {
        Map<String, Object> r1 = new java.util.HashMap<>();
        r1.put("id", 1L);
        r1.put("levelType", "professional");
        r1.put("level", 1);
        r1.put("score", 92);
        r1.put("status", "passed");
        r1.put("examDate", "2026-06-05");
        Map<String, Object> r2 = new java.util.HashMap<>();
        r2.put("id", 2L);
        r2.put("levelType", "professional");
        r2.put("level", 2);
        r2.put("score", 0);
        r2.put("status", "pending");
        r2.put("examDate", null);
        return List.of(r1, r2);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> buildStats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalPoints", 120);
        stats.put("consecutiveCheckInDays", 3);
        stats.put("totalPoemsLearned", 15);
        stats.put("totalCreations", 2);
        stats.put("currentLevel", 1);
        stats.put("nextLevelProgress", 60);
        stats.put("reviewCount", 2);
        stats.put("mapOwnedCount", 3);
        stats.put("certificateCount", 1);
        stats.put("followersCount", 5);
        stats.put("followingCount", 8);
        stats.put("favoritesCount", 12);
        return stats;
    }

    @Override
    public List<FlowerCommandHistoryResponse> getFlowerHistory() {
        FlowerCommandHistoryResponse r1 = new FlowerCommandHistoryResponse();
        r1.setId(1L);
        r1.setKeyword("花");
        r1.setContent("夜来风雨声，花落知多少");
        r1.setScore(10);
        r1.setCreatedAt("2026-06-10T14:30:00");

        FlowerCommandHistoryResponse r2 = new FlowerCommandHistoryResponse();
        r2.setId(2L);
        r2.setKeyword("月");
        r2.setContent("举头望明月，低头思故乡");
        r2.setScore(10);
        r2.setCreatedAt("2026-06-11T09:15:00");

        FlowerCommandHistoryResponse r3 = new FlowerCommandHistoryResponse();
        r3.setId(3L);
        r3.setKeyword("春");
        r3.setContent("春眠不觉晓，处处闻啼鸟");
        r3.setScore(0);
        r3.setCreatedAt("2026-06-11T10:00:00");

        return List.of(r1, r2, r3);
    }

    @Override
    public List<FlowerCommandRankingResponse> getFlowerRanking() {
        FlowerCommandRankingResponse r1 = new FlowerCommandRankingResponse();
        r1.setUserId(1L);
        r1.setNickname("诗词小达人");
        r1.setTotalScore(120);
        r1.setRank(1);

        FlowerCommandRankingResponse r2 = new FlowerCommandRankingResponse();
        r2.setUserId(2L);
        r2.setNickname("飞花剑客");
        r2.setTotalScore(95);
        r2.setRank(2);

        FlowerCommandRankingResponse r3 = new FlowerCommandRankingResponse();
        r3.setUserId(3L);
        r3.setNickname("月下独酌");
        r3.setTotalScore(88);
        r3.setRank(3);

        return List.of(r1, r2, r3);
    }

    @Override
    public List<CreationRankingResponse> getCreationRankings() {
        CreationRankingResponse r1 = new CreationRankingResponse();
        r1.setId(1L);
        r1.setTitle("夏日闲吟");
        r1.setAuthor("诗词小达人");
        r1.setScore(85);
        r1.setLikeCount(12);

        CreationRankingResponse r2 = new CreationRankingResponse();
        r2.setId(2L);
        r2.setTitle("秋思");
        r2.setAuthor("落叶知秋");
        r2.setScore(78);
        r2.setLikeCount(8);

        CreationRankingResponse r3 = new CreationRankingResponse();
        r3.setId(3L);
        r3.setTitle("春江花月夜");
        r3.setAuthor("清风明月");
        r3.setScore(92);
        r3.setLikeCount(25);

        return List.of(r3, r1, r2);
    }
}
