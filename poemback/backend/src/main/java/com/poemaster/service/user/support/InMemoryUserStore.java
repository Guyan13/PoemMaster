package com.poemaster.service.user.support;

import com.poemaster.dto.auth.LoginResponse;
import com.poemaster.dto.user.UserResponse;
import com.poemaster.dto.user.UserUpdateRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryUserStore {

    private final AtomicLong userIdGenerator = new AtomicLong(3L);
    private final Map<Long, UserRecord> users = new ConcurrentHashMap<>();
    private final Map<String, Long> accessTokens = new ConcurrentHashMap<>();
    private final Map<String, Long> refreshTokens = new ConcurrentHashMap<>();
    private final Map<Long, UserExtra> extras = new ConcurrentHashMap<>();

    public InMemoryUserStore() {
        seedUser(1L, "poet001", "13800138000", "诗词小达人", "123456");
        seedUser(2L, "poet002", "13900139000", "云水知音", "123456");
        seedUser(3L, "poet003", "13700137000", "长安月影", "123456");
    }

    public synchronized UserRecord createUser(String username, String phone, String nickname, String encodedPassword) {
        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (phone != null && !phone.isBlank() && findByPhone(phone) != null) {
            throw new IllegalArgumentException("手机号已注册");
        }

        long id = userIdGenerator.incrementAndGet();
        UserRecord user = new UserRecord(id, username, phone, nickname, encodedPassword);
        users.put(id, user);
        extras.put(id, createDefaultExtra(nickname));
        return user;
    }

    public UserRecord findByUsername(String username) {
        return users.values().stream().filter(item -> item.username.equals(username)).findFirst().orElse(null);
    }

    public UserRecord findByPhone(String phone) {
        return users.values().stream().filter(item -> phone != null && phone.equals(item.phone)).findFirst().orElse(null);
    }

    public UserRecord findByUsernameOrPhone(String account) {
        UserRecord byUsername = findByUsername(account);
        return byUsername != null ? byUsername : findByPhone(account);
    }

    public UserRecord getById(Long userId) {
        return users.get(userId);
    }

    public UserRecord resolveByAccessToken(String token) {
        Long userId = accessTokens.get(token);
        return userId == null ? null : users.get(userId);
    }

    public Long resolveUserIdByRefreshToken(String token) {
        return refreshTokens.get(token);
    }

    public LoginResponse issueTokens(UserRecord user) {
        String accessToken = "spring-access-" + UUID.randomUUID();
        String refreshToken = "spring-refresh-" + UUID.randomUUID();
        return issueTokens(user, accessToken, refreshToken, 86400L);
    }

    public LoginResponse issueTokens(UserRecord user, String accessToken, String refreshToken, Long expiresIn) {
        bindTokens(user.id, accessToken, refreshToken);

        LoginResponse response = new LoginResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(expiresIn);
        response.setUser(toLoginUser(user));
        return response;
    }

    public void bindTokens(Long userId, String accessToken, String refreshToken) {
        accessTokens.put(accessToken, userId);
        refreshTokens.put(refreshToken, userId);
    }

    public void removeTokens(Long userId) {
        accessTokens.entrySet().removeIf(entry -> entry.getValue().equals(userId));
        refreshTokens.entrySet().removeIf(entry -> entry.getValue().equals(userId));
    }

    public void resetPassword(String phone, String encodedPassword) {
        UserRecord user = findByPhone(phone);
        if (user == null) {
            throw new IllegalArgumentException("手机号未注册");
        }
        user.passwordHash = encodedPassword;
        removeTokens(user.id);
    }

    public UserResponse updateUser(Long userId, UserUpdateRequest request) {
        UserRecord user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (request.getNickname() != null) {
            user.nickname = request.getNickname();
        }
        if (request.getAvatarUrl() != null) {
            user.avatarUrl = request.getAvatarUrl();
        }
        if (request.getAvatarText() != null) {
            user.avatarText = request.getAvatarText();
        }
        if (request.getSignature() != null) {
            user.signature = request.getSignature();
        }
        if (request.getGender() != null) {
            user.gender = request.getGender();
        }
        if (request.getBirthday() != null) {
            user.birthday = request.getBirthday();
        }
        return toUserResponse(user);
    }

    public UserResponse toUserResponse(UserRecord user) {
        if (user == null) {
            return null;
        }
        UserResponse response = new UserResponse();
        response.setId(user.id);
        response.setUsername(user.username);
        response.setNickname(user.nickname);
        response.setAvatarUrl(user.avatarUrl);
        response.setAvatarText(user.avatarText);
        response.setSignature(user.signature);
        response.setGender(user.gender);
        response.setBirthday(user.birthday);
        response.setLevel(user.level);
        response.setLevelType(user.levelType);
        response.setTotalPoints(user.totalPoints);
        response.setLevelProgress(user.levelProgress);
        UserExtra extra = getExtra(user.id);
        response.setLevelCompleted(extra.levelCompleted);
        response.setTotalLevels(extra.totalLevels);
        response.setContestsJoined(extra.contestsJoined);
        response.setPosts(extra.posts);
        response.setFollowers(extra.followers);
        response.setRegionalRank((Integer) extra.rankings.getOrDefault("regionalRank", 999));
        return response;
    }

    @SuppressWarnings("checkstyle:CyclomaticComplexity")
    public Map<String, Object> getRankings(Long userId, String type, String regionCode) {
        String boardType = type == null || type.isBlank() ? "regional" : type;
        List<Map<String, Object>> ranked = users.values().stream()
            .map(user -> rankingItem(user, getExtra(user.id), regionCode))
            .sorted(rankComparator(boardType))
            .toList();

        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> myRank = null;
        for (int index = 0; index < ranked.size(); index++) {
            Map<String, Object> item = new LinkedHashMap<>(ranked.get(index));
            item.put("rank", index + 1);
            list.add(item);
            if (String.valueOf(item.get("id")).equals(String.valueOf(userId))) {
                myRank = item;
            }
        }

        if (myRank == null && users.containsKey(userId)) {
            UserRecord user = users.get(userId);
            myRank = rankingItem(user, getExtra(userId), regionCode);
            myRank.put("rank", list.size() + 1);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("type", boardType);
        response.put("regionCode", regionCode == null || regionCode.isBlank() ? "河北" : regionCode);
        response.put("list", list);
        response.put("myRank", myRank);
        response.put("regional", Map.of("rank", myRank == null ? 999 : myRank.get("rank"), "totalUsers", list.size()));
        response.put("global", Map.of("rank", myRank == null ? 9999 : myRank.get("rank"), "totalUsers", list.size()));
        return response;
    }

    public UserExtra getExtra(Long userId) {
        UserRecord user = users.get(userId);
        String nickname = user == null ? "新诗友" : user.nickname;
        return extras.computeIfAbsent(userId, key -> createDefaultExtra(nickname));
    }

    public void syncLevelProgress(Long userId, int levelCompleted, int totalLevels, int percent) {
        UserRecord user = users.get(userId);
        if (user == null) {
            return;
        }
        user.levelProgress = Math.max(0, Math.min(percent, 100));
        UserExtra extra = getExtra(userId);
        extra.levelCompleted = Math.max(0, levelCompleted);
        extra.totalLevels = Math.max(1, totalLevels);
        user.totalPoints = Math.max(user.totalPoints, 1000 + extra.levelCompleted * 120 + extra.feihuaPoints / 5 + extra.contestWins * 30);
    }

    public void recordFlowerScore(Long userId, int score) {
        UserRecord user = users.get(userId);
        if (user == null || score <= 0) {
            return;
        }
        UserExtra extra = getExtra(userId);
        extra.feihuaPoints += score;
        user.totalPoints += score;
    }

    public void recordContestResult(Long userId, boolean win) {
        UserRecord user = users.get(userId);
        if (user == null) {
            return;
        }
        UserExtra extra = getExtra(userId);
        extra.contestMatches += 1;
        if (win) {
            extra.contestWins += 1;
            user.totalPoints += 60;
        } else {
            user.totalPoints += 10;
        }
    }

    private LoginResponse.UserInfo toLoginUser(UserRecord user) {
        LoginResponse.UserInfo info = new LoginResponse.UserInfo();
        info.setId(user.id);
        info.setUsername(user.username);
        info.setNickname(user.nickname);
        info.setAvatarUrl(user.avatarUrl);
        info.setLevel(user.level);
        info.setTotalPoints(user.totalPoints);
        return info;
    }

    private void seedUser(Long id, String username, String phone, String nickname, String encodedPassword) {
        UserRecord user = new UserRecord(id, username, phone, nickname, encodedPassword);
        if ("诗词小达人".equals(nickname)) {
            user.totalPoints = 1280;
        }
        if ("云水知音".equals(nickname)) {
            user.totalPoints = 8840;
        }
        if ("长安月影".equals(nickname)) {
            user.totalPoints = 9820;
        }
        users.put(id, user);
        userIdGenerator.set(Math.max(userIdGenerator.get(), id));
        extras.put(id, createDefaultExtra(nickname));
    }

    private UserExtra createDefaultExtra(String nickname) {
        UserExtra extra = new UserExtra();
        extra.levelCompleted = 0;
        extra.totalLevels = 30;
        extra.contestsJoined = 0;
        extra.feihuaPoints = 0;
        extra.contestWins = 0;
        extra.contestMatches = 0;
        extra.posts = 0;
        extra.followers = 0;
        extra.creations = new CopyOnWriteArrayList<>(List.of(
            work(1L, "我的第一首诗", "原创", "今天", 88, "互评2")
        ));
        extra.postsList = new CopyOnWriteArrayList<>(List.of(
            socialPost(1L, "feeling", "感悟分享", "小满读诗有感", "从欧阳修的小满诗里读到了初夏最轻的一层风。", List.of("节气诗词", "小满"), 12, 3, 1, "approved", "已通过", "今天 14:30")
        ));
        extra.favorites = new CopyOnWriteArrayList<>(List.of(
            favorite(1L, "静夜思", "诗词", "今天")
        ));
        extra.following = new CopyOnWriteArrayList<>(List.of(
            socialUser(2L, "云水知音", 6, "宋词爱好者", false),
            socialUser(3L, "长安月影", 8, "区域榜前十", false)
        ));
        extra.followersList = new CopyOnWriteArrayList<>(List.of(
            socialUser(11L, "松风照月", 5, "刚关注你", true),
            socialUser(12L, "月下书生", 8, "热爱飞花令", true)
        ));
        extra.records = new CopyOnWriteArrayList<>(List.of(
            record(1L, "📖", "诗词背诵", "开始诗韵一级", "已建立个人过级档案", "刚刚")
        ));
        extra.plans = new CopyOnWriteArrayList<>(List.of(
            plan(1L, "每日背诵1首诗", "每天", "20:30", 0, 7, true)
        ));
        extra.achievements = new CopyOnWriteArrayList<>(List.of(
            achievement("ach-1", "启蒙诗友", "完成首次诗词学习", "🌱", true),
            achievement("ach-2", "熟读百首", "累计背诵100首诗词", "📚", false)
        ));
        extra.recentActivity = new CopyOnWriteArrayList<>(List.of(
            activity("profile", nickname + " 完成了账号初始化", "今天")
        ));
        extra.rankings = new ConcurrentHashMap<>(Map.of(
            "regionalRank", 999,
            "regionalTotalUsers", 1000,
            "globalRank", 9999,
            "globalTotalUsers", 50000
        ));
        if ("诗词小达人".equals(nickname)) {
            extra.levelCompleted = 7;
            extra.contestsJoined = 12;
            extra.feihuaPoints = 1860;
            extra.contestWins = 12;
            extra.contestMatches = 15;
            extra.posts = 8;
            extra.followers = 528;
            extra.rankings.put("regionalRank", 42);
        } else if ("云水知音".equals(nickname)) {
            extra.levelCompleted = 21;
            extra.contestsJoined = 3;
            extra.feihuaPoints = 5120;
            extra.contestWins = 34;
            extra.contestMatches = 39;
            extra.posts = 2;
            extra.followers = 37;
            extra.rankings.put("regionalRank", 218);
        } else if ("长安月影".equals(nickname)) {
            extra.levelCompleted = 24;
            extra.contestsJoined = 18;
            extra.feihuaPoints = 4360;
            extra.contestWins = 38;
            extra.contestMatches = 42;
            extra.posts = 15;
            extra.followers = 936;
            extra.rankings.put("regionalRank", 9);
        }
        return extra;
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static Map<String, Object> work(Long id, String title, String type, String time, int score, String review) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("type", type);
        data.put("time", time);
        data.put("score", score);
        data.put("review", review);
        data.put("aiScore", score);
        data.put("reviewCount", Math.max(0, score / 10 - 6));
        return data;
    }

    private static Map<String, Object> favorite(Long id, String title, String type, String time) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("type", type);
        data.put("time", time);
        return data;
    }

    private static Map<String, Object> socialUser(Long id, String name, int level, String bio, boolean canFollowBack) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("name", name);
        data.put("nickname", name);
        data.put("avatar", name.substring(0, 1));
        data.put("level", level);
        data.put("bio", bio);
        data.put("canFollowBack", canFollowBack);
        return data;
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static Map<String, Object> socialPost(Long id, String type, String typeName, String title, String content,
                                                  List<String> tags, int likes, int comments, int shares,
                                                  String auditStatus, String auditLabel, String time) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("type", type);
        data.put("typeName", typeName);
        data.put("typeClass", type);
        data.put("title", title);
        data.put("content", content);
        data.put("tags", tags);
        data.put("likes", likes);
        data.put("comments", comments);
        data.put("shares", shares);
        data.put("auditStatus", auditStatus);
        data.put("auditLabel", auditLabel);
        data.put("time", time);
        return data;
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static Map<String, Object> record(Long id, String icon, String module, String title, String desc, String time) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("icon", icon);
        data.put("module", module);
        data.put("title", title);
        data.put("desc", desc);
        data.put("time", time);
        return data;
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static Map<String, Object> plan(Long id, String title, String freq, String remind, int done, int total, boolean enabled) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("title", title);
        data.put("freq", freq);
        data.put("remind", remind);
        data.put("done", done);
        data.put("total", total);
        data.put("enabled", enabled);
        return data;
    }

    private static Map<String, Object> achievement(String id, String name, String description, String icon, boolean unlocked) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", id);
        data.put("name", name);
        data.put("description", description);
        data.put("icon", icon);
        data.put("unlocked", unlocked);
        return data;
    }

    private static Map<String, Object> activity(String type, String description, String date) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("type", type);
        data.put("description", description);
        data.put("date", date);
        return data;
    }

    public static Map<String, Object> paginate(List<Map<String, Object>> source, Integer page, Integer size) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int fromIndex = Math.min((safePage - 1) * safeSize, source.size());
        int toIndex = Math.min(fromIndex + safeSize, source.size());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", new ArrayList<>(source.subList(fromIndex, toIndex)));
        result.put("page", safePage);
        result.put("size", safeSize);
        result.put("total", source.size());
        return result;
    }

    private Map<String, Object> rankingItem(UserRecord user, UserExtra extra, String regionCode) {
        int contestWinRate = extra.contestMatches == 0 ? 0 : Math.round(extra.contestWins * 100f / extra.contestMatches);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.id);
        data.put("avatar", user.avatarText == null || user.avatarText.isBlank() ? "诗" : user.avatarText);
        data.put("name", user.nickname);
        data.put("title", user.levelType == null ? "诗词达人" : levelTitle(user.levelType));
        data.put("level", user.level);
        data.put("region", regionCode == null || regionCode.isBlank() ? "河北" : regionCode);
        data.put("passedLevel", extra.levelCompleted);
        data.put("totalPoints", user.totalPoints);
        data.put("feihuaPoints", extra.feihuaPoints);
        data.put("contestWinRate", contestWinRate);
        data.put("contestWins", extra.contestWins);
        data.put("contestMatches", extra.contestMatches);
        data.put("progress", user.levelProgress);
        return data;
    }

    private Comparator<Map<String, Object>> rankComparator(String type) {
        return switch (type) {
            case "level" -> Comparator.comparingInt(item -> -numberValue(item.get("passedLevel")));
            case "feihua" -> Comparator.comparingInt(item -> -numberValue(item.get("feihuaPoints")));
            case "contest" -> Comparator
                .<Map<String, Object>>comparingInt(item -> -numberValue(item.get("contestWinRate")))
                .thenComparingInt(item -> -numberValue(item.get("contestWins")));
            default -> Comparator.comparingInt(item -> -numberValue(item.get("totalPoints")));
        };
    }

    private static int numberValue(Object value) {
        if (value == null) {
            return 0;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private static String levelTitle(String levelType) {
        return switch (levelType) {
            case "professional" -> "青莲船长";
            case "overseas" -> "诗词远航";
            default -> "诗词达人";
        };
    }

    public Map<String, Object> getMyPosts(Long userId, Integer page, Integer size) {
        return paginate(getExtra(userId).postsList, page, size);
    }

    public Map<String, Object> getFollowing(Long userId, Integer page, Integer size) {
        return paginate(getExtra(userId).following, page, size);
    }

    public Map<String, Object> getFollowers(Long userId, Integer page, Integer size) {
        return paginate(getExtra(userId).followersList, page, size);
    }

    public void followUser(Long userId, Long targetUserId) {
        UserExtra extra = getExtra(userId);
        boolean exists = extra.following.stream().anyMatch(item -> String.valueOf(item.get("id")).equals(String.valueOf(targetUserId)));
        if (!exists) {
            extra.following.add(0, socialUser(targetUserId, "诗友" + targetUserId, 3, "新关注的诗友", false));
        }
    }

    public void unfollowUser(Long userId, Long targetUserId) {
        UserExtra extra = getExtra(userId);
        extra.following.removeIf(item -> String.valueOf(item.get("id")).equals(String.valueOf(targetUserId)));
    }

    public void recordLike(Long userId, Long poetryId) {
        UserExtra extra = getExtra(userId);
    }

    public void removeLike(Long userId, Long poetryId) {
        UserExtra extra = getExtra(userId);
    }

    public void addPoints(Long userId, int points) {
        UserRecord user = users.get(userId);
        if (user != null) {
            user.totalPoints = Math.max(0, user.totalPoints + points);
        }
    }

    public int getPoints(Long userId) {
        UserRecord user = users.get(userId);
        return user != null ? user.totalPoints : 0;
    }

    public void unlockCity(Long userId, String cityCode) {
        UserExtra extra = getExtra(userId);
    }

    public static final class UserRecord {
        private final Long id;
        private final String username;
        private final String phone;
        private String nickname;
        private String passwordHash;
        private String avatarUrl = "";
        private String avatarText = "诗";
        private String signature = "把每天读过的诗，留成自己的脚注";
        private Integer gender = 1;
        private LocalDate birthday = LocalDate.of(2000, 1, 1);
        private Integer level = 3;
        private String levelType = "professional";
        private Integer totalPoints = 1280;
        private Integer levelProgress = 0;

        private UserRecord(Long id, String username, String phone, String nickname, String passwordHash) {
            this.id = id;
            this.username = username;
            this.phone = phone;
            this.nickname = nickname;
            this.passwordHash = passwordHash;
        }

        public Long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getPhone() {
            return phone;
        }

        public String getNickname() {
            return nickname;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public String getAvatarUrl() {
            return avatarUrl;
        }

        public String getAvatarText() {
            return avatarText;
        }

        public String getSignature() {
            return signature;
        }

        public Integer getGender() {
            return gender;
        }

        public LocalDate getBirthday() {
            return birthday;
        }

        public Integer getLevel() {
            return level;
        }

        public String getLevelType() {
            return levelType;
        }

        public Integer getTotalPoints() {
            return totalPoints;
        }

        public Integer getLevelProgress() {
            return levelProgress;
        }
    }

    public static final class UserExtra {
        public int levelCompleted;
        public int totalLevels;
        public int contestsJoined;
        public int feihuaPoints;
        public int contestWins;
        public int contestMatches;
        public int posts;
        public int followers;
        public List<Map<String, Object>> postsList;
        public List<Map<String, Object>> following;
        public List<Map<String, Object>> followersList;
        public List<Map<String, Object>> creations;
        public List<Map<String, Object>> favorites;
        public List<Map<String, Object>> records;
        public List<Map<String, Object>> plans;
        public List<Map<String, Object>> achievements;
        public List<Map<String, Object>> recentActivity;
        public Map<String, Object> rankings;
    }
}
