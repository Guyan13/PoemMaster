# 03_Database — 诗达人数据库设计文档

> 版本：v1.0.0
> 状态：初稿（待三人站会Review）
> 规范：表名小写下划线 / 字段名小写下划线 / 逻辑删除统一字段 `deleted`

## 1. 命名规范

- 表名：`poemaster_{模块}_{实体}`，如 `poemaster_user`, `poemaster_poetry`
- 主键：`id`（BIGINT，自增）
- 时间戳：`created_at`, `updated_at`（TIMESTAMP WITH TIME ZONE）
- 逻辑删除：`deleted`（TINYINT，0=未删除，1=已删除）
- 外键：不建物理外键，应用层保证数据一致性

## 2. 核心表结构

### 2.1 用户模块

```sql
-- 用户表
CREATE TABLE poemaster_user (
    id                  BIGSERIAL PRIMARY KEY,
    username            VARCHAR(32) NOT NULL UNIQUE,
    nickname            VARCHAR(64) NOT NULL,
    password_hash       VARCHAR(128) NOT NULL,
    avatar_url          VARCHAR(512),
    phone               VARCHAR(20) UNIQUE,
    email               VARCHAR(128) UNIQUE,
    gender              SMALLINT DEFAULT 0 COMMENT '0未知 1男 2女',
    birthday            DATE,
    status              SMALLINT DEFAULT 1 COMMENT '0禁用 1正常',
    level               SMALLINT DEFAULT 1 COMMENT '当前过级等级 1-10',
    level_type          VARCHAR(16) DEFAULT 'professional' COMMENT 'professional|international',
    total_points        INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_user ADD COLUMN signature VARCHAR(256) COMMENT '个性签名';
-- ALTER TABLE poemaster_user ADD COLUMN region VARCHAR(64) COMMENT '所在区域（省/市/区）';
-- ALTER TABLE poemaster_user ADD COLUMN level_progress INT DEFAULT 0 COMMENT '过级进度百分比 0-100';

-- 用户关注表
CREATE TABLE poemaster_user_follow (
    id                  BIGSERIAL PRIMARY KEY,
    follower_id         BIGINT NOT NULL COMMENT '关注者',
    following_id        BIGINT NOT NULL COMMENT '被关注者',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(follower_id, following_id)
);

-- 用户收藏表
CREATE TABLE poemaster_user_favorite (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    target_type         VARCHAR(32) NOT NULL COMMENT 'poetry|post|contest',
    target_id           BIGINT NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, target_type, target_id)
);

-- 用户设置表
CREATE TABLE poemaster_user_settings (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    push_enabled        BOOLEAN DEFAULT TRUE COMMENT '推送开关',
    sound_enabled       BOOLEAN DEFAULT TRUE COMMENT '音效开关',
    font_size           VARCHAR(16) DEFAULT 'normal' COMMENT 'normal|large|xlarge',
    theme               VARCHAR(16) DEFAULT 'light' COMMENT 'light|dark',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.2 诗词模块

```sql
-- 诗词库表
CREATE TABLE poemaster_poetry (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(128) NOT NULL,
    author              VARCHAR(64) NOT NULL,
    dynasty             VARCHAR(32) NOT NULL COMMENT '唐/宋/元/明/清/现代/其他',
    content             TEXT NOT NULL,
    annotation          TEXT COMMENT '注释',
    translation         TEXT COMMENT '译文',
    appreciation        TEXT COMMENT '赏析',
    tags                VARCHAR(256) COMMENT '标签，逗号分隔',
    image_url           VARCHAR(512) COMMENT '配图URL',
    audio_url           VARCHAR(512) COMMENT '朗诵音频URL',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_poetry ADD COLUMN difficulty SMALLINT DEFAULT 1 COMMENT '难度 1-5';

-- 飞花令记录表
CREATE TABLE poemaster_flower_command (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    keyword             VARCHAR(16) NOT NULL COMMENT '关键字',
    input_poetry        TEXT NOT NULL COMMENT '用户输入的诗句',
    is_valid            BOOLEAN NOT NULL COMMENT '是否有效',
    score               INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 飞花令房间表
CREATE TABLE poemaster_flower_room (
    id                  BIGSERIAL PRIMARY KEY,
    keyword             VARCHAR(16) NOT NULL COMMENT '对战关键字',
    mode                VARCHAR(32) NOT NULL COMMENT 'battle_royale|duel',
    host_id             BIGINT NOT NULL COMMENT '房主ID',
    status              VARCHAR(32) DEFAULT 'waiting' COMMENT 'waiting|ready|playing|finished',
    max_players         INT DEFAULT 10,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    finished_at         TIMESTAMPTZ,
    deleted             SMALLINT DEFAULT 0
);

-- 飞花令房间成员表
CREATE TABLE poemaster_flower_room_player (
    id                  BIGSERIAL PRIMARY KEY,
    room_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    is_ready            BOOLEAN DEFAULT FALSE,
    score               INT DEFAULT 0,
    eliminated          BOOLEAN DEFAULT FALSE,
    forfeited           BOOLEAN DEFAULT FALSE COMMENT '是否中途退出',
    joined_at           TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(room_id, user_id)
);

-- 诗词创作表
CREATE TABLE poemaster_poetry_creation (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    theme               VARCHAR(64) NOT NULL COMMENT '主题',
    content             TEXT NOT NULL,
    ai_score            INT COMMENT 'AI评分 0-100',
    ai_comment          TEXT COMMENT 'AI评语',
    is_published        BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_poetry_creation ADD COLUMN genre VARCHAR(16) DEFAULT 'original' COMMENT 'tang|song|original';
```

### 2.3 赛事模块

```sql
-- 赛事表
CREATE TABLE poemaster_contest (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(128) NOT NULL,
    season              VARCHAR(32) NOT NULL COMMENT '赛季，如2024春',
    stage               VARCHAR(32) NOT NULL COMMENT 'registration|preliminary|semifinal|final|finished',
    description         TEXT,
    registration_start  TIMESTAMPTZ,
    registration_end    TIMESTAMPTZ,
    contest_start       TIMESTAMPTZ,
    contest_end         TIMESTAMPTZ,
    max_participants    INT DEFAULT 10000,
    entry_fee_points    INT DEFAULT 0 COMMENT '报名积分',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 赛事报名表
CREATE TABLE poemaster_contest_registration (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    status              VARCHAR(32) DEFAULT 'registered' COMMENT 'registered|qualified|eliminated|winner',
    rank_number         INT COMMENT '最终排名',
    score               INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(contest_id, user_id)
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_contest_registration ADD COLUMN real_name VARCHAR(64) COMMENT '真实姓名';
-- ALTER TABLE poemaster_contest_registration ADD COLUMN id_card VARCHAR(32) COMMENT '身份证号';
-- ALTER TABLE poemaster_contest_registration ADD COLUMN phone VARCHAR(20) COMMENT '手机号';
-- ALTER TABLE poemaster_contest_registration ADD COLUMN accuracy DECIMAL(5,2) COMMENT '正确率';
-- ALTER TABLE poemaster_contest_registration ADD COLUMN used_time VARCHAR(16) COMMENT '答题用时';

-- 赛事题目表
CREATE TABLE poemaster_contest_question (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    stage               VARCHAR(32) NOT NULL,
    question_type       VARCHAR(32) NOT NULL COMMENT 'choice|fill_blank|poetry_recite|creation',
    content             TEXT NOT NULL,
    options             JSONB COMMENT '选项（选择题）',
    answer              TEXT NOT NULL,
    score               INT DEFAULT 10,
    time_limit_seconds  INT DEFAULT 30,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 赛事答题记录表
CREATE TABLE poemaster_contest_answer (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    question_id         BIGINT NOT NULL,
    user_answer         TEXT,
    is_correct          BOOLEAN,
    score               INT DEFAULT 0,
    answer_time_ms      INT COMMENT '答题耗时毫秒',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.4 地图模块

```sql
-- 城市诗词表
CREATE TABLE poemaster_city_poetry (
    id                  BIGSERIAL PRIMARY KEY,
    city_name           VARCHAR(64) NOT NULL,
    city_code           VARCHAR(16) NOT NULL UNIQUE COMMENT '行政区划代码',
    latitude            DECIMAL(10, 7) NOT NULL,
    longitude           DECIMAL(10, 7) NOT NULL,
    poetry_id           BIGINT NOT NULL COMMENT '代表诗词ID',
    description         TEXT COMMENT '城市与诗词的关联说明',
    unlock_radius_meters INT DEFAULT 5000 COMMENT '解锁半径（米）',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 占领记录表
CREATE TABLE poemaster_city_occupation (
    id                  BIGSERIAL PRIMARY KEY,
    city_poetry_id      BIGINT NOT NULL,
    user_id             BIGINT,
    team_id             BIGINT,
    occupied_at         TIMESTAMPTZ DEFAULT NOW(),
    points_earned       INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 团队表
CREATE TABLE poemaster_team (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(64) NOT NULL,
    leader_id           BIGINT NOT NULL,
    max_members         INT DEFAULT 5,
    total_points        INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_team ADD COLUMN invite_code VARCHAR(8) COMMENT '邀请码';

-- 团队成员表
CREATE TABLE poemaster_team_member (
    id                  BIGSERIAL PRIMARY KEY,
    team_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    role                VARCHAR(16) DEFAULT 'member' COMMENT 'leader|member',
    joined_at           TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(team_id, user_id)
);

-- 免票景点表
CREATE TABLE poemaster_scenic_spot (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(128) NOT NULL,
    city_name           VARCHAR(64) NOT NULL,
    location            VARCHAR(256),
    poetry_ids          JSONB COMMENT '关联诗词ID数组',
    tasks               JSONB COMMENT '背诵/填空任务',
    claimed_status      VARCHAR(32) DEFAULT 'ready' COMMENT 'ready|doing|passed|locked',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 免票领取记录表
CREATE TABLE poemaster_free_ticket_claim (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    spot_id             BIGINT NOT NULL,
    status              VARCHAR(32) DEFAULT 'claimed' COMMENT 'claimed|used|expired',
    claimed_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, spot_id)
);
```

### 2.5 学习模块

```sql
-- 学习计划表
CREATE TABLE poemaster_learning_plan (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    title               VARCHAR(128) NOT NULL,
    freq                VARCHAR(32) NOT NULL COMMENT 'daily|weekly',
    remind_time         TIME COMMENT '提醒时间',
    done                INT DEFAULT 0,
    total               INT DEFAULT 1,
    enabled             BOOLEAN DEFAULT TRUE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 学习记录表
CREATE TABLE poemaster_learning_record (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    module              VARCHAR(32) NOT NULL COMMENT 'recite|flower_command|exam|contest',
    title               VARCHAR(128) NOT NULL,
    description         TEXT,
    icon                VARCHAR(16),
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.6 等级模块

```sql
-- 等级考试表
CREATE TABLE poemaster_level_exam (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    level               SMALLINT NOT NULL COMMENT '考试等级 1-10',
    level_type          VARCHAR(16) NOT NULL COMMENT 'professional|international',
    status              VARCHAR(32) DEFAULT 'in_progress' COMMENT 'in_progress|passed|failed',
    total_score         INT DEFAULT 0,
    passing_score       INT NOT NULL,
    started_at          TIMESTAMPTZ DEFAULT NOW(),
    finished_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_level_exam ADD COLUMN correct_count INT DEFAULT 0;
-- ALTER TABLE poemaster_level_exam ADD COLUMN total_count INT DEFAULT 0;

-- 题库表
CREATE TABLE poemaster_question_bank (
    id                  BIGSERIAL PRIMARY KEY,
    level               SMALLINT NOT NULL,
    level_type          VARCHAR(16) NOT NULL,
    question_type       VARCHAR(32) NOT NULL COMMENT 'choice|fill_blank|recite|appreciation|creation|translation|pinyin',
    category            VARCHAR(32) NOT NULL COMMENT 'tang|song|yuan|modern|general',
    content             TEXT NOT NULL,
    options             JSONB,
    answer              TEXT NOT NULL,
    score               INT DEFAULT 10,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.7 互动模块

```sql
-- 内容帖子表
CREATE TABLE poemaster_post (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    post_type           VARCHAR(32) NOT NULL COMMENT 'text|audio|image|mixed',
    title               VARCHAR(128),
    content             TEXT,
    media_urls          JSONB COMMENT '媒体文件URL数组',
    tags                VARCHAR(256),
    view_count          INT DEFAULT 0,
    like_count          INT DEFAULT 0,
    comment_count       INT DEFAULT 0,
    status              VARCHAR(32) DEFAULT 'pending' COMMENT 'pending|approved|rejected',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ↑ 如需补字段，可执行：
-- ALTER TABLE poemaster_post ADD COLUMN quality_score INT DEFAULT 0 COMMENT '内容质量分';
-- ALTER TABLE poemaster_post ADD COLUMN shares INT DEFAULT 0 COMMENT '转发数';
-- ALTER TABLE poemaster_post ADD COLUMN visibility VARCHAR(16) DEFAULT 'public' COMMENT 'public|friends';

-- 评论表
CREATE TABLE poemaster_comment (
    id                  BIGSERIAL PRIMARY KEY,
    post_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    parent_id           BIGINT DEFAULT 0 COMMENT '0为一级评论，否则为回复ID',
    content             TEXT NOT NULL,
    like_count          INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 点赞表
CREATE TABLE poemaster_like (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    target_type         VARCHAR(32) NOT NULL COMMENT 'post|comment|creation|poetry',
    target_id           BIGINT NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, target_type, target_id)
);
```

### 2.8 积分商城模块

```sql
-- 积分商城商品表
CREATE TABLE poemaster_shop_item (
    id                  BIGSERIAL PRIMARY KEY,
    category            VARCHAR(32) NOT NULL COMMENT 'permission|resource|event',
    name                VARCHAR(128) NOT NULL,
    description         TEXT,
    rule                VARCHAR(256) COMMENT '使用规则说明',
    points              INT NOT NULL COMMENT '所需积分',
    icon                VARCHAR(16),
    stock               INT DEFAULT -1 COMMENT '-1表示无限',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 积分兑换记录表
CREATE TABLE poemaster_exchange_record (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    item_id             BIGINT NOT NULL COMMENT '关联shop_item',
    points              INT NOT NULL COMMENT '消耗积分',
    status              VARCHAR(32) DEFAULT 'completed' COMMENT 'completed|refunded',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.9 积分与通知模块

```sql
-- 积分流水表
CREATE TABLE poemaster_point_log (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    points              INT NOT NULL COMMENT '正数为获得，负数为消费',
    source_type         VARCHAR(32) NOT NULL COMMENT 'game|contest|level|daily_checkin|exchange|purchase|forfeit',
    source_id           BIGINT COMMENT '关联业务ID',
    description         VARCHAR(256),
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- 通知表
CREATE TABLE poemaster_notification (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    type                VARCHAR(32) NOT NULL COMMENT 'comment|like|follow|contest|system',
    title               VARCHAR(128) NOT NULL,
    content             TEXT,
    target_type         VARCHAR(32),
    target_id           BIGINT,
    is_read             BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.10 私信模块

```sql
-- 私信表
CREATE TABLE poemaster_private_message (
    id                  BIGSERIAL PRIMARY KEY,
    from_user_id        BIGINT NOT NULL,
    to_user_id          BIGINT NOT NULL,
    content             TEXT NOT NULL,
    content_type        VARCHAR(16) DEFAULT 'text' COMMENT 'text|emoji',
    is_read             BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.10.1 搜索模块

```sql
-- 搜索历史表
CREATE TABLE poemaster_search_history (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    keyword             VARCHAR(128) NOT NULL,
    search_type         VARCHAR(32) DEFAULT 'all' COMMENT 'all|poetry|user|creation|post',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.12 反馈模块

```sql
-- 用户反馈表
CREATE TABLE poemaster_feedback (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    content             TEXT NOT NULL,
    status              VARCHAR(32) DEFAULT 'submitted' COMMENT 'submitted|processing|resolved|closed',
    reply               TEXT COMMENT '客服回复',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

### 2.13 实名认证模块

```sql
-- 实名认证表
CREATE TABLE poemaster_identity_verify (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    real_name           VARCHAR(64) NOT NULL,
    id_card             VARCHAR(32) NOT NULL,
    phone               VARCHAR(20) NOT NULL,
    status              VARCHAR(32) DEFAULT 'pending' COMMENT 'pending|success|failed',
    verified_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);
```

## 3. 索引设计

```sql
-- 用户模块
CREATE INDEX idx_user_phone ON poemaster_user(phone) WHERE deleted = 0;
CREATE INDEX idx_user_status ON poemaster_user(status) WHERE deleted = 0;
CREATE INDEX idx_follow_follower ON poemaster_user_follow(follower_id) WHERE deleted = 0;
CREATE INDEX idx_favorite_user ON poemaster_user_favorite(user_id) WHERE deleted = 0;

-- 诗词模块
CREATE INDEX idx_poetry_dynasty ON poemaster_poetry(dynasty) WHERE deleted = 0;
CREATE INDEX idx_poetry_author ON poemaster_poetry(author) WHERE deleted = 0;
CREATE INDEX idx_flower_user ON poemaster_flower_command(user_id) WHERE deleted = 0;

-- 赛事模块
CREATE INDEX idx_contest_stage ON poemaster_contest(stage) WHERE deleted = 0;
CREATE INDEX idx_registration_contest ON poemaster_contest_registration(contest_id) WHERE deleted = 0;
CREATE INDEX idx_registration_user ON poemaster_contest_registration(user_id) WHERE deleted = 0;

-- 地图模块
CREATE INDEX idx_city_code ON poemaster_city_poetry(city_code) WHERE deleted = 0;
CREATE INDEX idx_occupation_city ON poemaster_city_occupation(city_poetry_id) WHERE deleted = 0;
CREATE INDEX idx_scenic_city ON poemaster_scenic_spot(city_name) WHERE deleted = 0;
CREATE INDEX idx_team_invite ON poemaster_team(invite_code) WHERE deleted = 0;

-- 学习模块
CREATE INDEX idx_plan_user ON poemaster_learning_plan(user_id) WHERE deleted = 0;
CREATE INDEX idx_record_user ON poemaster_learning_record(user_id) WHERE deleted = 0;

-- 互动模块
CREATE INDEX idx_post_user ON poemaster_post(user_id) WHERE deleted = 0;
CREATE INDEX idx_post_status ON poemaster_post(status) WHERE deleted = 0;
CREATE INDEX idx_comment_post ON poemaster_comment(post_id) WHERE deleted = 0;
CREATE INDEX idx_like_user ON poemaster_like(user_id) WHERE deleted = 0;

-- 通知模块
CREATE INDEX idx_notification_user_read ON poemaster_notification(user_id, is_read) WHERE deleted = 0;

-- 积分商城模块
CREATE INDEX idx_shop_cat ON poemaster_shop_item(category) WHERE deleted = 0;
CREATE INDEX idx_exchange_user ON poemaster_exchange_record(user_id) WHERE deleted = 0;

-- 私信模块
CREATE INDEX idx_message_users ON poemaster_private_message(from_user_id, to_user_id) WHERE deleted = 0;

-- 搜索模块
CREATE INDEX idx_search_user ON poemaster_search_history(user_id) WHERE deleted = 0;

-- 飞花令房间
CREATE INDEX idx_flower_room_status ON poemaster_flower_room(status) WHERE deleted = 0;
CREATE INDEX idx_flower_room_player ON poemaster_flower_room_player(room_id) WHERE deleted = 0;

-- 反馈模块
CREATE INDEX idx_feedback_user ON poemaster_feedback(user_id) WHERE deleted = 0;

-- 实名认证模块
CREATE INDEX idx_identity_user ON poemaster_identity_verify(user_id) WHERE deleted = 0;
```

## 4. 待决策事项

1. `poemaster_poetry` 表数据量预估：万首级，是否需要全文搜索扩展（pg_trgm / ElasticSearch）？
2. 地图模块城市坐标精度：高德GCJ-02坐标系是否需要WGS84转换存储？
3. 等级题库数据量：每级约500题，是否需要按等级分表或分区？
4. UGC内容审核状态流转：`pending → approved → (可选rejected)` 是否需要加 `reviewed_by` 字段记录审核人？
5. 是否需要专门的学习记录/计划/反馈/私信模块的 Redis 缓存策略？