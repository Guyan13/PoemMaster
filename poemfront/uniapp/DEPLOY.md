# 诗达人 APP 云打包交付文档

## 一、本次清理摘要（Phase 5：去 Mock + 云打包准备）

| 文件 | 动作 | 状态 |
|------|------|------|
| `services/request.js` | APP-PLUS 环境已强制走 ECS 真实后端（`39.97.243.153:8080`），不走 `10.0.2.2:3000` Mock | ✅ 已确认 |
| `pages/login/index.vue` | 无 `mockCode` 自动填入等调试残留 | ✅ 已确认 |
| `pages/home/feihualing.vue` | 删除 `poemBank`、`randomPoem`、`submitBotPoem`、`submitOpponentPoem`、`scorePoem` 及所有 catch 本地回退逻辑；`initBattle` 增加无 `activeRoomId` 拦截 | ✅ 已清理 |
| `mock-proxy/config.js` | `prod` 配置已指向 `39.97.243.153:8080` | ✅ 已确认 |
| `manifest.json` | `app-plus` 配置完整，含明文流量许可、网络/存储/定位权限、高德地图 Key | ✅ 已确认 |

## 二、HBuilderX 云打包步骤

1. 打开 **HBuilderX**，导入项目 `poemfront/uniapp`
2. 点击菜单栏 **发行 -> 原生 App-云打包**
3. 在弹窗中配置：
   - **Android 包名**：`com.poemaster.app`（或你在 DCloud 开发者中心申请的包名）
   - **证书**：使用 DCloud 公用测试证书（快速验证）或上传自有 `.keystore`
   - **渠道**：勾选 **Android apk**
   - **广告/权限**：按需关闭广告 SDK，保留网络与定位权限
4. 点击 **打包**，等待云端构建（约 2-5 分钟）
5. 打包成功后，在控制台下载 `.apk` 文件

## 三、打包前自检清单

- [ ] `manifest.json` 中 `app-plus.distribute.android.usesCleartextTraffic` 为 `true`（允许 HTTP 明文访问 ECS）
- [ ] `manifest.json` 中 `versionName` / `versionCode` 已更新（如需发新版）
- [ ] 真机或模拟器可正常访问 `http://39.97.243.153:8080/api/v1`（确认 ECS 防火墙放行 8080）
- [ ] 登录页、飞花令、地图、过级等核心页面无 `mock`、`test`、`调试` 字样残留
- [ ] App 图标与启动图已替换为正式素材（`static/logo.png`、`static/launch.png`）

## 四、APK 验证清单

安装到 Android 真机/模拟器后逐项验证：

| 模块 | 验证点 | 预期结果 |
|------|--------|----------|
| **网络** | 首次启动能否加载首页推荐诗词 | 数据来自 ECS，非本地 Mock |
| **登录** | 密码登录 / 短信验证码登录 | 走 `POST /auth/login` 或 `POST /auth/sms-login` |
| **飞花令** | 点击「开始对战」-> 匹配 -> 进入房间 | 必须出现「连接状态」卡片，对手为真实用户或 AI 后端 |
| **地图** | 打开地图页，查看城市列表与排名 | 数据来自 `GET /map/cities` 与 `GET /map/rankings` |
| **过级** | 开始考试 -> 提交 -> 看结果 | 走 `POST /levels/exams/start` 与 `POST /levels/exams/{id}/submit` |
| **积分商城** | 查看商品列表与兑换记录 | 走 `GET /shop/items` 与 `GET /shop/exchange-records` |
| **社交** | 发帖、评论、点赞、关注 | 均走 `POST /interactions/posts/...` 等真实接口 |
| **断网容错** | 关闭 WiFi/移动数据后刷新页面 | 显示「网络连接异常，请检查网络后重试」，**不应出现本地模拟数据** |

## 五、后端连接确认

- **ECS 公网 IP**：`39.97.243.153`
- **API 基地址**：`http://39.97.243.153:8080/api/v1`
- **WebSocket**：`ws://39.97.243.153:8080/ws`
- **环境**：Spring Boot + PostgreSQL + Redis（systemd 托管）

> 注意：当前 ECS 使用 HTTP 明文传输。若后续升级为 HTTPS，需同步修改 `request.js` 中的 `DEFAULT_SPRING_BASE_URL` 与 `mock-proxy/config.js` 的 `prod` 配置。

---

*文档生成时间：2026-06-15*
