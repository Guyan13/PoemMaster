# Pomeback — 诗达人后端服务

> 本仓库为「诗达人」App 的**后端唯一真理源**，承载业务逻辑、接口契约、Mock 服务、MCP 协议中枢及全部架构文档。

---

## 仓库定位

| 维度 | 说明 |
|:---|:---|
| **所属系统** | 诗达人（古典诗词智能学习平台） |
| **技术栈** | Spring Boot 3.2.5 / Java 17 / PostgreSQL 15 / Redis 7 / WebSocket (STOMP) |
| **配套仓库** | [poemfront](https://codeup.aliyun.com/6708806c1c80af57f902d17f/24-S4-AIP/24-S4-402/YSQ_Poem/poemfront.git)（uni-app + Vue3 管理后台） |
| **部署形态** | 阿里云 ECS / Docker 容器 |
| **维护者** | 郑琦琛（架构兼后端开发） |

---

## 目录结构
pomeback/
├── docs/                    # 【真理之源】需求 / 架构 / 数据库 / API 契约 / 状态流转 / 审查记录
│   ├── 01_PRD.md           # 产品需求文档（访谈式生成）
│   ├── 02_Architecture.md  # 架构基准（技术栈、依赖层、鉴权）
│   ├── 03_Database.md      # 数据库设计（ER 图、表结构、索引规约）
│   ├── 04_API.md           # 接口契约（OpenAPI 3.1，前后端唯一基准）
│   ├── flow/               # 六大功能区状态流转文档
│   └── reviews/            # 多模型交叉审查产物
│
├── backend/                 # 【Spring Boot 业务代码】
│   ├── src/main/java/       # Java 源码（Types → Config → Repo → Service → Runtime → UI）
│   ├── src/main/resources/  # 配置 / MyBatis XML
│   ├── src/test/java/       # ArchUnit / 单元 / 集成测试
│   └── docker/              # docker-compose.yml（PostgreSQL + Redis）
│
├── mcp-server/              # 【MCP 协议中枢】AI 代理的 USB-C 接口
│   ├── src/tools/           # query_database / get_api_contract / check_architecture 等
│   └── src/transports/      # STDIO（Claude Code）+ SSE（Cursor/Trae/局域网）
│
├── mock/                    # 【统一 Mock 服务】前端开发期唯一数据源
│   ├── server.js            # Express（端口 3000）
│   └── data/                # 8 模块 JSON 数据文件
│
├── scripts/                 # 【工程化脚本】一键启动 / 检查 / 部署
│   ├── start-all.bat        # Windows 一键启动全栈
│   ├── start-backend.bat    # 单独启动 Spring Boot
│   ├── start-mock.bat       # 单独启动 Mock
│   ├── start-mcp.bat        # 单独启动 MCP Server
│   └── check-all.bat        # 全量检查（编译 + 测试 + 架构 + 规约）
│
└── assets/                  # 【素材层】测试数据 / Prompt 存档 / 原始需求


---

## 快速启动

### 环境要求

| 组件 | 版本 | 验证命令 |
|:---|:---|:---|
| Java | 17 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Node.js | 20 LTS | `node --version` |
| Docker Desktop | 最新 | `docker --version` |

### 一键启动（Windows）

```batch
cd D:\projects\poemaster\pomeback\scripts
start-all.bat

服务启动后访问：
| 服务               | 地址                          | 用途        |
| :--------------- | :-------------------------- | :-------- |
| Mock Server      | <http://localhost:3000>     | 前端开发期 API |
| MCP Server (SSE) | <http://localhost:3001/sse> | AI 代理工具接口 |
| Spring Boot      | <http://localhost:8080>     | 后端业务 API  |



单独启动：
        :: 数据库（PostgreSQL + Redis）
        start-db.bat

        :: Mock 服务
        start-mock.bat

        :: MCP Server（STDIO 模式）
        start-mcp.bat stdio

        :: MCP Server（SSE 模式）
        start-mcp.bat sse

        :: Spring Boot
        start-backend.bat


核心规约
依赖层强制顺序（不可逆）
Types(entity/dto/enums) → Config → Repo(mapper/repository) → Service → Runtime(websocket/scheduler) → UI(controller)

Service 层禁止写 SQL
Controller 层禁止写业务逻辑
违反 = ArchUnit 测试失败 = CI 门禁拦截
阿里嵩山版硬约束（节选）
| 规则 | 示例                                                |
| :- | :------------------------------------------------ |
| 命名 | `UserService` / `UserMapper`，禁止 `UserServiceImpl` |
| 表名 | `sys_user`（小写下划线），索引 `idx_user_id`                |
| 日志 | `log.info("用户{}登录", userId)`，禁止字符串拼接              |
| 删除 | 逻辑删除字段 `deleted`，禁止物理删除                           |


完整规约见 .cursorrules。

协作方式
前端如何读取接口契约
禁止直接 clone 本仓库。前端（A/C）通过 MCP Server 读取：
            // 在 AI 会话中调用
            mcp://contracts/get_api_contract?path=/api/v1/poetry/list&method=GET

跨仓库检查
poemfront 创建 MR 时，自动触发 MCP Server 校验：
提取前端代码中的 API 调用路径
校验是否存在于 docs/04_API.md
不匹配则 MR 评论标注：⚠️ 调用未定义接口 /api/v1/xxx

验证命令
:: 后端编译 + 测试
cd backend && mvn clean test

:: 架构依赖层检查
mvn test -Dtest=*DependencyRulesTest

:: MCP Server 编译
cd ../mcp-server && npm run build

:: 全量检查
cd ../scripts && check-all.bat

::: 依赖生命周期检查（Node.js >=20 + 过期依赖 + 安全漏洞）
cd ../scripts && check-dependencies.bat

提交规范：
feat: 新增功能
fix: 修复 Bug
docs: 文档更新
test: 补充测试
chore: 工程化调整

相关链接
| 资源         | 地址                                                                                              |
| :--------- | :---------------------------------------------------------------------------------------------- |
| 前端仓库       | <https://codeup.aliyun.com/6708806c1c80af57f902d17f/24-S4-AIP/24-S4-402/YSQ_Poem/poemfront.git> |
| 云效流水线      | 云效控制台 →  poemaster-team →  poemback → 流水线                                                       |
| MCP 规范     | <https://modelcontextprotocol.io>                                                               |
| 阿里 Java 手册 | <https://github.com/alibaba/p3c>                                                                |

No Spec, No Code.
所有生成动作必须以 docs/ 目录文件为绝对基准。


保存后执行：

```batch
cd D:\projects\poemaster\poemback

git add README.md

git commit -m "docs: 添加项目 README"

git push origin master
