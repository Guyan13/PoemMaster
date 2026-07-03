> **宪法级文档 — 只读**  
> 本文档凝结团队工程共识与历史血泪教训，具宪法效力。任何修改须经全员MR审批，禁止AI代理或个体私自变更。如需修订，须在评审会议提出并获全员一致通过。

# PoemMaster团队宪法

## 站会规则
- 格式：昨天完成（具体到文件/接口名）→今天计划→阻塞点

## 代码审查制度
- 合并到master必须至少1人Review（B作为架构师Review A/C）
- AI生成代码必须经过Reviewer Agent扫描（docs/reviews/留痕）
- **Generator/Evaluator 分离**：生成代码的Agent与评审Agent必须为不同上下文，禁止自产自审
- Review不通过打回修改，禁止私下绕过

## 问题升级机制
- 卡住2小时必须喊出来，三人一起解决
- 卡住4小时必须调整方案或砍需求
- AI代理陷入循环（Plan→Code→Fail→Plan）超过3次，人类接管

## Harness分阶段验证（P1迭代总结）
- **阶段不可分割**：基础设施→编译→测试→ArchUnit→规约扫描→依赖生命周期，每阶段绿灯后方可推进（Mock同步已冻结，见下文）
- **禁止跳阶段**：上阶段未通过，禁止以“先推进再补”为由进入下阶段
- **计划先审视后执行**：启动编码前必须按Harness思维重新审视计划，识别Reviewer缺失、依赖层混乱、粒度过粗、测试阻塞等问题

## 血泪教训（P1补全迭代沉淀）
- **测试数据必须自洽**：如10题考试passingScore不可设为85，否则断言必然失败
- **重载方法Mock需显式类型**：Mockito对重载方法（如`deleteById(Long)`）推断可能歧义，需用`eq()`或显式类型限定
- **新增依赖必须同步Mock**：Service引入新注入（如`SimpMessagingTemplate`），测试必须同步注入并验证行为
- **Redis键必须统一前缀**：禁止随意拼接，统一格式`poem:{module}:{entity}:{id}`
- **WebSocket必须JWT握手鉴权**：`access_token`从query param解析，禁止无鉴权开放连接
- **新模块必须补充ArchUnit规则**：新增`websocket`层等必须同步补充依赖层约束
- **Mock冻结期**：Service层行为变更不再强制同步`mock/`。历史Mock保留供本地H5开发降级使用，新模块不再维护Mock数据与路由
- **Mockito轻量优先**：单元测试优先使用`@ExtendWith(MockitoExtension.class)`，禁止滥用`@SpringBootTest`
- **P3C 环境异常熔断**：本地 Maven 仓库中 `p3c-pmd` 插件 jar 损坏时，禁止重复尝试 `mvn p3c:p3c`，应直接标记为环境异常并跳过，避免无意义耗时
- **Mock 语法校验（条件触发）**：仅当 `mock/` 目录有实际变更时，使用 `node -c <file>` 做静态语法检查；禁止直接启动 `server.js` 做长时间运行验证

## 文档即代码
- 接口契约、数据库变更、部署配置必须随代码提交
- 禁止私人文档（钉钉/微信/口头约定 = 不存在）

## 冲突解决
- 代码冲突由最后提交者负责解决
- 解决不了找原作者一起处理
- 接口冲突以docs/04_API.md为准
