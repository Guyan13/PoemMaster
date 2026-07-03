# PoemMaster 诗词大师 - 项目部署指南

## 一、项目架构

```
poemaster/
├── poemback/                  # 后端仓库
│   ├── backend/               # Spring Boot 3.2 后端
│   │   ├── src/main/java/     # Java 源码
│   │   ├── src/main/resources/# 配置文件 (application.yml)
│   │   └── pom.xml            # Maven 构建
│   ├── mock/                  # Express Mock 服务
│   ├── mcp-server/            # MCP 协议服务
│   ├── scripts/               # 部署脚本
│   └── docs/                  # 项目文档
└── poemfront/                 # 前端仓库
    └── uniapp/                # uni-app (Vue 3) 前端
        ├── pages/             # 页面
        ├── services/          # API 封装
        └── pages.json         # 路由配置
```

| 组件 | 技术栈 | 端口 | 仓库 |
|------|--------|------|------|
| 后端 API | Spring Boot 3.2 + Java 17 + Maven + MyBatis-Plus 3.5 | 8080 | poemback |
| 前端 | uni-app (Vue 3) + HBuilderX 5.07 | HBuilderX 运行 | poemfront |
| 数据库 | PostgreSQL 15+ | 5432 | ECS 本地 |
| 缓存 | Redis 7+ | 6379 | ECS 本地 |
| Mock | Express.js + Node.js 20+ | 3001 | poemback/mock |
| MCP Server | TypeScript + Node.js 20+ | 3002 | poemback/mcp-server |

## 二、环境要求

### 开发环境（Windows）
| 软件 | 版本要求 | 用途 |
|------|----------|------|
| JDK | 17+ | 后端编译和运行 |
| Maven | 3.8+ | 后端构建 |
| Node.js | 20+ | Mock / MCP Server |
| HBuilderX | 5.07+ | uni-app 前端开发 |
| Git | 2.x | 代码管理 |
| PostgreSQL | 15+ | 开发数据库（可选，可连 ECS） |
| Redis | 7+ | 开发缓存（可选，可连 ECS） |

### ECS 服务器（Alibaba Cloud Linux / CentOS 7+）
| 软件 | 安装命令 |
|------|----------|
| JDK 17 | `sudo yum install -y java-17-openjdk-devel` |
| PostgreSQL 15 | `sudo yum install -y postgresql15-server` |
| Redis 7 | `sudo yum install -y redis` |
| Nginx | `sudo yum install -y nginx` |

## 三、克隆代码

```bash
cd D:\projects\poemaster

# 后端仓库（包含 backend + mock + mcp-server + scripts + docs）
git clone https://codeup.aliyun.com/6708806c1c80af57f902d17f/24-S4-AIP/24-S4-402/YSQ_Poem/poemback.git poemback

# 前端仓库
git clone https://codeup.aliyun.com/6708806c1c80af57f902d17f/24-S4-AIP/24-S4-402/YSQ_Poem/poemfront.git poemfront
```

## 四、后端构建

### 4.1 本地编译（Windows / macOS）

```bash
cd D:\projects\poemaster\poemback

# 完整构建（跳过测试和代码风格检查）
mvn -f backend/pom.xml clean package -DskipTests -Dmaven.test.skip=true -Dcheckstyle.skip=true

# 输出：backend/target/poemaster-backend-1.0.0.jar（约 50MB）
```

### 4.2 Maven 验证命令

```bash
# 仅编译
mvn -f backend/pom.xml clean compile -DskipTests -Dcheckstyle.skip=true

# 运行测试
mvn -f backend/pom.xml clean test -Dcheckstyle.skip=true

# 架构检查
mvn -f backend/pom.xml test -Dtest=*DependencyRulesTest -Dcheckstyle.skip=true
```

## 五、数据库初始化

### 5.1 创建数据库

```sql
-- 连接 PostgreSQL
sudo -u postgres psql

-- 创建数据库和用户
CREATE USER poemaster WITH PASSWORD 'your_password';
CREATE DATABASE poemaster OWNER poemaster;
\c poemaster
GRANT ALL ON SCHEMA public TO poemaster;
```

### 5.2 项目核心表（DDL 需从 docs/03_Database.md 获取）

主要表包括：
- `poemaster_user` — 用户表
- `poemaster_poetry_creation` — 诗词创作
- `poemaster_flower_room` — 飞花令房间
- `poemaster_map_room` — 地图对局房间
- `poemaster_team` — 队伍
- `poemaster_contest` — 赛事
- `poemaster_post` / `poemaster_comment` — 社区帖子/评论
- `poemaster_level_exam` — 过级考试
- `poemaster_achievement` — 成就
- `poemaster_point_task` — 积分任务

### 5.3 常用补列命令

```bash
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS title VARCHAR(200);"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS status VARCHAR(50);"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS review_count INTEGER DEFAULT 0;"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS reviewed_by BIGINT;"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS review_remark TEXT;"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS rejected_at TIMESTAMP;"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_poetry_creation ADD COLUMN IF NOT EXISTS original_content TEXT;"
sudo -u postgres psql -d poemaster -c "ALTER TABLE poemaster_flower_room ADD COLUMN IF NOT EXISTS started_at TIMESTAMP;"
```

## 六、后端部署到 ECS

### 6.1 上传 jar

```bash
# 本机执行（Windows PowerShell）
scp "D:\projects\poemaster\poemback\backend\target\poemaster-backend-1.0.0.jar" demo@8.141.96.143:/tmp/
```

### 6.2 SSH 到服务器部署

```bash
ssh demo@8.141.96.143
sudo cp /tmp/poemaster-backend-1.0.0.jar /opt/poemaster/
sudo systemctl restart poemaster
```

### 6.3 systemd 服务文件

在 ECS 上创建 `/etc/systemd/system/poemaster.service`：

```ini
[Unit]
Description=PoemMaster Backend
After=network.target postgresql.service redis.service

[Service]
User=demo
WorkingDirectory=/opt/poemaster
ExecStart=/usr/bin/java -jar /opt/poemaster/poemaster-backend-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### 6.4 服务管理

```bash
sudo systemctl daemon-reload
sudo systemctl enable poemaster     # 开机自启
sudo systemctl start poemaster      # 启动
sudo systemctl stop poemaster       # 停止
sudo systemctl restart poemaster    # 重启
sudo systemctl status poemaster     # 状态
sudo journalctl -u poemaster -f --no-pager  # 实时日志
```

## 七、应用配置

### 7.1 主配置文件 `backend/src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  application:
    name: poemaster-backend
  datasource:
    url: jdbc:postgresql://localhost:5432/poemaster
    username: poemaster
    password: ${DB_PASSWORD:poemaster}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 20
  data:
    redis:
      host: localhost
      port: 6379
  jackson:
    property-naming-strategy: LOWER_CAMEL_CASE

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.slf4j.Slf4jImpl

jwt:
  secret: ${JWT_SECRET:your-jwt-secret-key}
  expiration: 86400000

oss:
  endpoint: ${OSS_ENDPOINT:}
  access-key: ${OSS_ACCESS_KEY:}
  secret-key: ${OSS_SECRET_KEY:}
  bucket: ${OSS_BUCKET:}
```

### 7.2 生产环境变量

在 `/etc/environment` 或 systemd service 文件中设置：

```bash
DB_PASSWORD=strong_password
JWT_SECRET=your_jwt_secret
```

## 八、前端运行

### 8.1 打开项目

1. 启动 HBuilderX 5.07+
2. **文件 → 打开目录** → 选择 `D:\projects\poemaster\poemfront\uniapp`
3. 等待项目索引和依赖解析完成

### 8.2 配置 API 地址

编辑 `uniapp/services/request.js`：

```javascript
const ECS_HOST = '8.141.96.143'  // ECS 公网 IP
const DEFAULT_SPRING_BASE_URL = `http://${ECS_HOST}/api/v1`
```

### 8.3 运行项目

- **浏览器调试**：工具栏 → 运行 → 运行到浏览器 → Chrome
- **真机预览**：工具栏 → 运行 → 运行到手机/模拟器 → 扫码预览
- **打包发布**：发行 → 原生 App 云打包 / 网站 H5

## 九、Mock 服务（可选，开发用）

```bash
cd D:\projects\poemaster\poemback\mock
npm install
node server.js
# 运行在 http://localhost:3001
```

## 十、MCP Server（可选，开发用）

```bash
cd D:\projects\poemaster\poemback\mcp-server
npm install
npx tsc --noEmit   # 类型检查
```

## 十一、Redis 维护命令

```bash
# 查看飞花令匹配队列
redis-cli ZRANGE "poem:flower:queue:all" 0 -1

# 查看地图匹配队列
redis-cli ZRANGE "poem:map:queue:all" 0 -1

# 清空匹配缓存（系统异常恢复时使用）
redis-cli KEYS "poem:flower:*" | xargs redis-cli DEL
redis-cli KEYS "poem:map:*" | xargs redis-cli DEL
redis-cli KEYS "poem:match:*" | xargs redis-cli DEL
redis-cli KEYS "poem:game:*" | xargs redis-cli DEL

# 检查 Redis 连接
redis-cli PING
```

## 十二、健康检查

```bash
# 后端存活
curl http://8.141.96.143:8080/api/v1/health

# 登录测试
curl -X POST http://8.141.96.143:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"123456"}'

# Redis
redis-cli -h 8.141.96.143 PING
```

## 十三、故障排查速查表

| 现象 | 检查命令 | 常见原因 |
|------|----------|----------|
| 前端请求失败 | `curl http://8.141.96.143:8080/api/v1/health` | ECS_HOST 配置错误 / 后端未启动 |
| 500 服务器内部错误 | `journalctl -u poemaster -f --no-pager` | DB 列缺失 / SQL 语法错误 |
| 401 认证失败 | 检查 `cache.get('token')` | Token 过期需重新登录 |
| WebSocket 失败 | 检查 `WebSocketConfig.java` | 是否去掉了 `.withSockJS()` |
| column does not exist | 看后端堆栈日志 | 执行 `ALTER TABLE ... ADD COLUMN` |
| DB 连接失败 | `psql -h localhost -U poemaster -d poemaster` | 密码错误 / pg_hba.conf 配置 |
| Redis 连接失败 | `redis-cli PING` | Redis 服务未启动 |

## 十四、Redis Key 设计参考

| Key 模式 | 说明 |
|----------|------|
| `poem:flower:queue:all` | 飞花令全局匹配队列 (ZSet) |
| `poem:flower:room:{roomId}` | 飞花令房间状态 (Hash) |
| `poem:flower:match:{matchId}` | 飞花令匹配详情 (Hash) |
| `poem:map:queue:all` | 地图对局匹配队列 (ZSet) |
| `poem:map:room:{roomId}` | 地图房间状态 (Hash) |
| `poem:map:user:{userId}` | 用户匹配状态 (Hash) |
| `poem:game:used:{roomId}` | 飞花令已用诗句去重 (Set) |
| `poem:match:lock` | 分布式锁 |
