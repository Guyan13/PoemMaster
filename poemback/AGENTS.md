> **规范级文档 — 只读**  
> 本文档定义仓库物理边界与验证标准。修改须经全员MR审批，禁止AI代理私自变更。

# Pomeback AGENTS.md - 后端仓入口地图

## 仓库定位
本仓 = Spring Boot后端 + PostgreSQL + Redis + 统一Mock + MCP Server + docs真理之源

## 关键路径
1. 需求 → docs/01_PRD.md
2. 架构 → docs/02_Architecture.md
3. 数据库 → docs/03_Database.md
4. 接口契约 → docs/04_API.md（前端通过MCP读取，禁止直接修改）
5. 状态流转 → docs/flow/*.md
6. 审查记录 → docs/reviews/*.md

## 物理边界
- backend/ 内只生成Java代码
- mcp-server/ 内只生成TypeScript代码（独立部署）
- mock/ 内只维护JSON数据与Express路由
- docs/ 内只维护Markdown契约（禁止AI生成业务代码时修改）

## 依赖层强制顺序（不可逆）
Types(entity/dto/enums) → Config → Repo(mapper/repository) → Service → Runtime(websocket/scheduler) → UI(controller)

## Harness验证命令（分阶段执行，禁止跳阶段）

> PowerShell 兼容性：优先使用 `cmd /c "cd dir && command"` 或 `mvn -f path/pom.xml` 避免解析失败。

| 阶段 | 命令 | 通过标准 |
|:---|:---|:---|
| 1 编译+测试 | `mvn -f backend/pom.xml clean test` | `BUILD SUCCESS` + `Failures: 0, Errors: 0` |
| 2 架构 | `mvn -f backend/pom.xml test -Dtest=*DependencyRulesTest` | 全部 PASS |
| 3 规约 | `mvn -f backend/pom.xml checkstyle:check` | `0 violations` |
| 4 MCP编译 | `cd mcp-server && npx tsc --noEmit` | 无输出 |
| 5 依赖生命周期 | `cd scripts && check-dependencies.bat` | Node.js ^>=20 + 0 audit issues + engines 一致 |
| 6 Mock语法（条件触发） | `node -c mock/server.js` | 仅当 `mock/**` 目录有变更时执行；`exitCode 0` |

### 增量验证（开发迭代时使用）
- 只测改动模块：`mvn -f backend/pom.xml test -Dtest=*LevelServiceImplTest`
- 跳过测试快速编译：`mvn -f backend/pom.xml clean compile -DskipTests`

## 禁止事项
- 禁止在Service层写SQL
- 禁止Controller层写业务逻辑
- 禁止修改docs/、AGENTS.md、CONSTITUTION.md（需全员MR审批）
- 禁止提交无测试的代码
- 禁止AI自产自审（Generator/Evaluator必须分离）
- 禁止在AGENTS.md写百科全书（保持≤100行）
- 禁止在 Node.js <20 环境下构建（mcp-server/ 与 mock/ package.json engines.node >=20）

## MCP工具（供前端AI代理调用）
- 查询数据库：mcp://poetry-db/query
- 读取接口契约：mcp://contracts/get_api_contract?path=/api/v1/xxx
- 读取PRD章节：mcp://prd/get_section?doc=01_PRD.md&section=核心功能区
- 架构检查：mcp://architecture/check
- 阿里规约扫描：mcp://alibaba-rule/check