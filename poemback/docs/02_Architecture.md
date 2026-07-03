# 02_Architecture — 诗达人系统架构文档

> 版本：v1.0.0
> 状态：初稿（待三人站会Review）

## 1. 技术栈全景

```
┌─────────────────────────────────────────────────────────────┐
│                         客户端层                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  uni-app App  │  │ Vue3 Admin   │  │  AI Agent (MCP)  │  │
│  │  (A成员)      │  │  (C成员)     │  │  (Claude/Claude) │  │
│  └──────┬───────┘  └──────┬───────┘  └────────┬─────────┘  │
└─────────┼─────────────────┼───────────────────┼────────────┘
          │                 │                   │
          ▼                 ▼                   ▼
┌─────────────────────────────────────────────────────────────┐
│                      API 网关层                               │
│         Spring Boot 3.2.5 + Spring Security + JWT            │
│              RESTful API + WebSocket (STOMP)                 │
└─────────────────────────────────────────────────────────────┘
          │                 │                   │
          ▼                 ▼                   ▼
┌─────────────────────────────────────────────────────────────┐
│                      业务服务层                               │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐  │
│  │ 用户服务  │ │ 诗词服务  │ │ 赛事服务  │ │ 互动服务      │  │
│  │ User     │ │ Poetry   │ │ Contest  │ │ Interaction  │  │
│  └──────────┘ └──────────┘ └──────────┘ └──────────────┘  │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐  │
│  │ 等级服务  │ │ 地图服务  │ │ 积分服务  │ │ 通知服务      │  │
│  │ Level    │ │ Map      │ │ Point    │ │ Notification │  │
│  └──────────┘ └──────────┘ └──────────┘ └──────────────┘  │
└─────────────────────────────────────────────────────────────┘
          │                 │                   │
          ▼                 ▼                   ▼
┌─────────────────────────────────────────────────────────────┐
│                      数据存储层                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │  PostgreSQL  │  │    Redis     │  │   阿里云OSS      │  │
│  │  业务主库     │  │   缓存/会话   │  │  文件/图片/音频   │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
          │                 │                   │
          ▼                 ▼                   ▼
┌─────────────────────────────────────────────────────────────┐
│                      基础设施层                               │
│         Docker Compose (本地) / 阿里云ECS (生产)              │
│              Nginx (反向代理 + 静态资源)                       │
└─────────────────────────────────────────────────────────────┘
```

## 2. 后端分层架构（强制依赖顺序）

```
UI Layer (Controller / WebSocketHandler / Scheduler)
    │
    ▼ (依赖)
Runtime Layer (WebSocket Service / Scheduler Service)
    │
    ▼ (依赖)
Service Layer (Business Logic)
    │
    ▼ (依赖)
Repository Layer (Mapper / MyBatis-Plus / Repository)
    │
    ▼ (依赖)
Config Layer (SecurityConfig / RedisConfig / WebSocketConfig)
    │
    ▼ (依赖)
Type Layer (Entity / DTO / Enum / VO)
```

**依赖规则（ArchUnit强制）**：

- `entity` / `dto` / `enums` → 不依赖任何层
- `config` → 仅可依赖 `entity/dto/enums`
- `mapper` / `repository` → 可依赖 `entity`
- `service` → 可依赖 `entity/dto/enums/mapper/repository`
- `websocket` / `scheduler` → 可依赖 `service/entity/dto`
- `controller` → 可依赖 `service/entity/dto/enums`

## 3. 模块划分

### 3.1 核心模块

| 模块     | 包路径                         | 职责                         |
| :------- | :----------------------------- | :--------------------------- |
| 用户模块 | `com.poemaster.user.*`         | 注册/登录/个人信息/关注/收藏 |
| 诗词模块 | `com.poemaster.poetry.*`       | 诗词库/飞花令/创作/猜诗      |
| 赛事模块 | `com.poemaster.contest.*`      | 诗词大会/报名/赛制/排名      |
| 地图模块 | `com.poemaster.map.*`          | 城市解锁/团队/占领/榜单      |
| 等级模块 | `com.poemaster.level.*`        | 过级考试/题库/成绩/证书      |
| 互动模块 | `com.poemaster.interaction.*`  | UGC/评论/点赞/审核           |
| 积分模块 | `com.poemaster.point.*`        | 积分获取/消费/商城           |
| 通知模块 | `com.poemaster.notification.*` | 站内信/推送/实时通知         |
| 搜索模块 | `com.poemaster.search.*`       | 全站搜索/联想/历史           |
| 私信模块 | `com.poemaster.message.*`      | 用户私信/会话/已读           |
| 反馈模块 | `com.poemaster.feedback.*`     | 意见反馈/客服回复            |
| 学习模块 | `com.poemaster.learning.*`     | 学习计划/学习记录/统计       |

### 3.2 基础设施模块

| 模块      | 包路径                      | 职责                        |
| :-------- | :-------------------------- | :-------------------------- |
| 安全      | `com.poemaster.security.*`  | JWT过滤器/权限注解/加密工具 |
| 配置      | `com.poemaster.config.*`    | 数据源/Redis/WebSocket/跨域 |
| 工具      | `com.poemaster.utils.*`     | 通用工具类/常量/响应包装    |
| WebSocket | `com.poemaster.websocket.*` | STOMP端点/消息处理器        |
| 定时任务  | `com.poemaster.scheduler.*` | 排行榜结算/赛事状态推进     |

## 4. 关键设计决策

### 4.1 认证与授权

- 采用 **JWT无状态认证**，Token有效期24小时，Refresh Token有效期7天
- Token Payload：userId, username, role, issuedAt, expiredAt
- 敏感接口（如发布内容、报名参赛）使用 `@PreAuthorize` 注解
- Admin后台接口单独权限域 `ROLE_ADMIN`

### 4.2 实时通信

- 诗词大会实时排名：WebSocket + STOMP协议，Topic `/topic/contest/{contestId}/ranking`
- 互动通知：WebSocket私信队列 `/user/queue/notifications`
- 心跳检测：每30秒Ping-Pong，超时90秒断开重连
- 飞花令房间对战：Topic `/topic/game/{roomId}`（实时诗句提交、积分变更、淘汰广播）
- 地图团队同步：Topic `/topic/map/team/{teamId}`（成员在线状态、占领变更）

### 4.3 缓存策略

| 数据         | 缓存键              | TTL   | 说明             |
| :----------- | :------------------ | :---- | :--------------- |
| 用户信息     | `user:{userId}`     | 30min | 登录后缓存       |
| 诗词内容     | `poetry:{poetryId}` | 24h   | 静态内容长缓存   |
| 排行榜       | `ranking:{type}`    | 5min  | 准实时，定时刷新 |
| 会话Token    | `token:{jti}`       | 24h   | JWT黑名单        |
| 验证码       | `captcha:{uuid}`    | 5min  | 注册/登录用      |
| 全站搜索结果 | `search:{keyword}`  | 10min | 高频查询缓存     |
| 商城商品     | `shop:items`        | 1h    | 商品列表较少变动 |

### 4.4 文件存储

- 用户上传（图片/音频）→ 阿里云OSS
- 上传流程：客户端直传（STS临时凭证）→ 服务端回调确认 → 保存URL到DB
- 文件命名：`{userId}/{yyyyMM}/{uuid}.{ext}`
- 图片压缩：OSS图片处理参数 `?x-oss-process=image/resize,w_800`

### 4.5 AI能力集成

| 场景                 | AI服务            | 调用方式                 |
| :------------------- | :---------------- | :----------------------- |
| 飞花令判题           | 百度文心一言API   | 同步HTTP调用，2秒超时    |
| 诗词创作评分         | 百度文心一言API   | 异步调用，结果回调或轮询 |
| 图片生成（猜诗配图） | 百度AI绘图        | 异步生成，OSS存储        |
| 内容审核（UGC）      | 百度文本/图像审核 | 同步调用，预审+人工复审  |

## 5. 部署架构

### 5.1 本地开发环境（当前阶段）

```
┌────────────────────────────────────────┐
│           开发机 (Windows)              │
│  ┌──────────┐  ┌──────────┐           │
│  │ 后端8080  │  │ 前端5173  │           │
│  │ SpringBoot│  │ Express  │           │
│  └──────────┘  └──────────┘           │
│  ┌──────────┐  ┌──────────┐           │
│  │ MCP服务   │  │ PostgreSQL│           │
│  │ (Stdio)  │  │  5432    │           │
│  └──────────┘  └──────────┘           │
│  ┌──────────┐                         │
│  │ Redis 6379│                         │
│  └──────────┘                         │
└────────────────────────────────────────┘
```

### 5.2 生产环境（远期）

- 阿里云ECS + RDS PostgreSQL + 云Redis
- Nginx负载均衡 + HTTPS
- OSS + CDN加速静态资源
- 阿里云监控 + SLS日志服务

## 6. 扩展点

1. **微服务拆分**：当用户量>10万时，将用户/诗词/赛事拆分为独立服务
2. **读写分离**：PostgreSQL主从架构，查询走从库
3. **消息队列**：引入RabbitMQ/Kafka，削峰填谷（如赛事报名高峰）
4. **ElasticSearch**：诗词全文搜索、UGC内容检索
5. **消息队列**：飞花令房间消息、互动通知可引入RabbitMQ解耦
6. **CDN加速**：图片/音频资源通过阿里云CDN加速分发