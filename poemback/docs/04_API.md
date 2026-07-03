# 04_API — 诗达人接口契约文档

> 版本：v1.0.0
> 状态：初稿（待三人站会Review）
> 规范：RESTful路径全小写 + 连字符 / 统一响应体 `Result<T>` / HTTP状态码语义化

## 1. 通用约定

### 1.1 基础信息

- Base URL：`http://localhost:8080/api/v1`（开发）/ `https://api.poemaster.com/api/v1`（生产）
- 统一响应体：

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1716144000000
}
```

### 1.2 认证方式

- 登录后获取 `accessToken`（Header: `Authorization: Bearer {token}`）
- Token过期返回 `code: 401`，需调用 `/auth/refresh` 刷新

### 1.3 分页参数

- 统一分页请求参数：`page`（从1开始）, `size`（默认10，最大100）
- 分页响应结构：

```json
{
  "list": [],
  "total": 100,
  "page": 1,
  "size": 10,
  "pages": 10
}
```

## 2. 认证模块

| 方法 | 路径             | 说明      | 认证                |
| :--- | :--------------- | :-------- | :------------------ |
| POST | `/auth/register` | 用户注册  | 否                  |
| POST | `/auth/login`    | 密码登录  | 否                  |
| POST | `/auth/refresh`  | 刷新Token | 是（Refresh Token） |
| POST | `/auth/logout`   | 退出登录  | 是                  |

### 2.2 验证码

| 方法 | 路径             | 说明           | 认证 |
| :--- | :--------------- | :------------- | :--- |
| GET  | `/auth/captcha`  | 获取图形验证码 | 否   |
| POST | `/auth/sms-code` | 发送短信验证码 | 否   |

### 2.1 注册

**Request:**

```json
{
  "username": "poet001",
  "password": "******",
  "nickname": "诗词小达人",
  "phone": "13800138000",
  "captchaUuid": "uuid",
  "captchaCode": "1234"
}
```

**Response:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accessToken": "eyJhbG...",
    "refreshToken": "eyJhbG...",
    "expiresIn": 86400,
    "user": {
      "id": 1,
      "username": "poet001",
      "nickname": "诗词小达人",
      "avatarUrl": "",
      "level": 1,
      "totalPoints": 0
    }
  }
}
```

## 3. 用户模块

| 方法   | 路径                     | 说明             | 认证 |
| :----- | :----------------------- | :--------------- | :--- |
| GET    | `/users/me`              | 获取当前用户信息 | 是   |
| PUT    | `/users/me`              | 更新个人信息     | 是   |
| GET    | `/users/{userId}`        | 查看他人主页     | 是   |
| POST   | `/users/{userId}/follow` | 关注用户         | 是   |
| DELETE | `/users/{userId}/follow` | 取消关注         | 是   |
| GET    | `/users/me/followers`    | 粉丝列表         | 是   |
| GET    | `/users/me/following`    | 关注列表         | 是   |
| GET    | `/users/me/favorites`    | 我的收藏         | 是   |

### 3.1 收藏与点赞

| 方法   | 路径                      | 说明         | 认证 |
| :----- | :------------------------ | :----------- | :--- |
| POST   | `/favorites`              | 添加收藏     | 是   |
| DELETE | `/favorites/{favoriteId}` | 取消收藏     | 是   |
| POST   | `/poetry/{poetryId}/like` | 点赞诗词     | 是   |
| DELETE | `/poetry/{poetryId}/like` | 取消点赞诗词 | 是   |

**添加收藏 Request:**

```json
{
  "targetType": "poetry",
  "targetId": 1
}
```

## 4. 核心功能区

### 4.1 飞花令

| 方法 | 路径                                   | 说明           | 认证 |
| :--- | :------------------------------------- | :------------- | :--- |
| GET  | `/poetry-games/flower-command/keyword` | 获取随机关键字 | 是   |
| POST | `/poetry-games/flower-command/submit`  | 提交诗句       | 是   |
| GET  | `/poetry-games/flower-command/history` | 历史记录       | 是   |
| GET  | `/poetry-games/flower-command/ranking` | 飞花令排行榜   | 否   |

**提交诗句 Request:**

```json
{
  "keyword": "花",
  "inputPoetry": "感时花溅泪，恨别鸟惊心"
}
```

**提交诗句 Response:**

```json
{
  "code": 200,
  "data": {
    "isValid": true,
    "matchedPoetry": {
      "id": 101,
      "title": "春望",
      "author": "杜甫",
      "content": "国破山河在，城春草木深。感时花溅泪，恨别鸟惊心。"
    },
    "score": 10,
    "timeUsedSeconds": 3.5
  }
}
```

### 4.1.2 飞花令房间对战（多人模式）

| 方法 | 路径                                                  | 说明             | 认证 |
| :--- | :---------------------------------------------------- | :--------------- | :--- |
| POST | `/poetry-games/flower-command/rooms`                  | 创建对战房间     | 是   |
| POST | `/poetry-games/flower-command/rooms/{roomId}/join`    | 加入房间         | 是   |
| POST | `/poetry-games/flower-command/rooms/{roomId}/ready`   | 确认准备         | 是   |
| POST | `/poetry-games/flower-command/rooms/{roomId}/submit`  | 提交诗句（对战） | 是   |
| POST | `/poetry-games/flower-command/rooms/{roomId}/forfeit` | 退出对局（扣分） | 是   |
| GET  | `/poetry-games/flower-command/rooms/{roomId}/result`  | 对局结果         | 是   |

### 4.2 诗词创作

| 方法 | 路径                                  | 说明             | 认证 |
| :--- | :------------------------------------ | :--------------- | :--- |
| GET  | `/poetry-games/creation/themes`       | 获取创作主题列表 | 是   |
| POST | `/poetry-games/creation`              | 提交创作         | 是   |
| GET  | `/poetry-games/creation/{id}`         | 查看创作详情     | 是   |
| POST | `/poetry-games/creation/{id}/publish` | 发布到互动区     | 是   |

### 4.2.1 诗词创作扩展

| 方法 | 路径                                    | 说明        | 认证 |
| :--- | :-------------------------------------- | :---------- | :--- |
| GET  | `/poetry-games/creation/templates`      | 创作模板    | 是   |
| POST | `/poetry-games/creation/{id}/ai-review` | AI评分/润色 | 是   |
| GET  | `/poetry-games/creation/{id}/reviews`   | 互评列表    | 是   |
| POST | `/poetry-games/creation/{id}/reviews`   | 提交互评    | 是   |
| GET  | `/poetry-games/creation/rankings`       | 年度榜单    | 否   |

### 4.3 看图猜诗

| 方法 | 路径                                           | 说明     | 认证 |
| :--- | :--------------------------------------------- | :------- | :--- |
| GET  | `/poetry-games/guess-poem/question`            | 获取题目 | 是   |
| POST | `/poetry-games/guess-poem/{questionId}/answer` | 提交答案 | 是   |

### 4.3.1 看图猜诗扩展

| 方法 | 路径                                      | 说明            | 认证 |
| :--- | :---------------------------------------- | :-------------- | :--- |
| GET  | `/poetry-games/guess-poem/questions`      | 题库列表        | 是   |
| POST | `/poetry-games/guess-poem/session/start`  | 开始一轮（5题） | 是   |
| POST | `/poetry-games/guess-poem/session/finish` | 结束一轮        | 是   |
| GET  | `/poetry-games/guess-poem/wrong-book`     | 错题本          | 是   |
| GET  | `/poetry-games/guess-poem/history`        | 历史记录        | 是   |

## 5. 诗词大会模块

| 方法 | 路径                                           | 说明                     | 认证 |
| :--- | :--------------------------------------------- | :----------------------- | :--- |
| GET  | `/contests`                                    | 赛事列表（可按状态筛选） | 否   |
| GET  | `/contests/{contestId}`                        | 赛事详情                 | 否   |
| POST | `/contests/{contestId}/register`               | 报名参赛                 | 是   |
| GET  | `/contests/{contestId}/ranking`                | 实时排名                 | 否   |
| GET  | `/contests/{contestId}/questions`              | 获取题目（需已报名）     | 是   |
| POST | `/contests/{contestId}/questions/{qid}/answer` | 提交答案                 | 是   |
| GET  | `/contests/history`                            | 历届赛事回顾             | 否   |
| GET  | `/contests/history/{contestId}/winners`        | 获奖名单                 | 否   |
| POST | `/contests/{contestId}/practice/start`         | 开始模拟训练             | 是   |

**WebSocket Topic:**

- 实时排名：`/topic/contest/{contestId}/ranking`
- 赛事状态变更：`/topic/contest/{contestId}/status`

### 5.1 模拟训练

| 方法 | 路径                                     | 说明         | 认证 |
| :--- | :--------------------------------------- | :----------- | :--- |
| POST | `/contests/{contestId}/practice/start`   | 开始模拟训练 | 是   |
| POST | `/contests/practice/submit`              | 提交练习答案 | 是   |
| POST | `/contests/practice/{practiceId}/finish` | 完成练习     | 是   |
| GET  | `/contests/practice/{practiceId}/result` | 练习结果     | 是   |
| GET  | `/contests/practice/history`             | 练习历史     | 是   |

### 5.2 实名认证

| 方法 | 路径                               | 说明         | 认证 |
| :--- | :--------------------------------- | :----------- | :--- |
| POST | `/users/me/identity-verify`        | 提交实名认证 | 是   |
| GET  | `/users/me/identity-verify/status` | 查询认证状态 | 是   |

## 6. 诗词地图模块

| 方法 | 路径                                     | 说明                         | 认证 |
| :--- | :--------------------------------------- | :--------------------------- | :--- |
| GET  | `/map/cities`                            | 获取全部城市诗词列表         | 否   |
| GET  | `/map/cities/{cityCode}`                 | 城市诗词详情                 | 否   |
| POST | `/map/cities/{cityCode}/unlock`          | 解锁城市（GPS校验）          | 是   |
| GET  | `/map/teams`                             | 团队榜单                     | 否   |
| POST | `/map/teams`                             | 创建团队                     | 是   |
| POST | `/map/teams/{teamId}/join`               | 加入团队                     | 是   |
| GET  | `/map/rankings`                          | 地图排行榜（个人/团队/城市） | 否   |
| POST | `/map/cities/{cityCode}/challenge/start` | 开始城市挑战                 | 是   |
| POST | `/map/challenge/submit`                  | 提交挑战答案                 | 是   |
| POST | `/map/challenge/{challengeId}/finish`    | 完成挑战                     | 是   |
| GET  | `/map/challenge/{challengeId}/result`    | 挑战结果                     | 是   |
| POST | `/map/teams/leave`                       | 退出团队                     | 是   |
| PUT  | `/map/teams`                             | 修改团队信息                 | 是   |
| POST | `/map/teams/invite`                      | 邀请成员                     | 是   |
| POST | `/map/teams/remove`                      | 移除成员                     | 是   |
| GET  | `/map/teams/my`                          | 我的团队                     | 是   |

### 6.1 免票专栏

| 方法 | 路径                               | 说明             | 认证 |
| :--- | :--------------------------------- | :--------------- | :--- |
| GET  | `/map/free-tickets`                | 免票景点列表     | 是   |
| GET  | `/map/free-tickets/{spotId}`       | 景点详情与任务   | 是   |
| POST | `/map/free-tickets/{spotId}/claim` | 完成挑战领取免票 | 是   |

## 7. 诗词过级模块

| 方法 | 路径                               | 说明         | 认证 |
| :--- | :--------------------------------- | :----------- | :--- |
| GET  | `/levels/profile`                  | 用户过级档案 | 是   |
| GET  | `/levels/exams`                    | 考试历史     | 是   |
| POST | `/levels/exams/start`              | 开始考试     | 是   |
| GET  | `/levels/exams/{examId}/questions` | 获取考试题目 | 是   |
| POST | `/levels/exams/{examId}/submit`    | 提交考试     | 是   |
| GET  | `/levels/questions/wrong`          | 错题回顾     | 是   |

**开始考试 Request:**

```json
{
  "level": 1,
  "levelType": "professional"
}
```

### 7.1 复习与错题

| 方法 | 路径                      | 说明           | 认证 |
| :--- | :------------------------ | :------------- | :--- |
| GET  | `/levels/review`          | 复习清单       | 是   |
| POST | `/levels/review/add`      | 添加到复习清单 | 是   |
| POST | `/levels/review/remove`   | 移出复习清单   | 是   |
| GET  | `/levels/questions/wrong` | 错题列表       | 是   |

## 8. 用户互动模块

| 方法   | 路径                                    | 说明                               | 认证 |
| :----- | :-------------------------------------- | :--------------------------------- | :--- |
| GET    | `/interactions/posts`                   | 内容列表（可按热度/时间/标签筛选） | 否   |
| GET    | `/interactions/posts/{postId}`          | 帖子详情                           | 否   |
| POST   | `/interactions/posts`                   | 发布内容                           | 是   |
| DELETE | `/interactions/posts/{postId}`          | 删除自己的帖子                     | 是   |
| POST   | `/interactions/posts/{postId}/comments` | 发表评论                           | 是   |
| GET    | `/interactions/posts/{postId}/comments` | 评论列表                           | 否   |
| POST   | `/interactions/posts/{postId}/likes`    | 点赞                               | 是   |
| DELETE | `/interactions/posts/{postId}/likes`    | 取消点赞                           | 是   |
| GET    | `/interactions/search`                  | 搜索（诗词/用户/话题）             | 否   |
| GET    | `/interactions/notifications`           | 通知列表                           | 是   |
| PUT    | `/interactions/notifications/{id}/read` | 标记已读                           | 是   |

**发布内容 Request:**

```json
{
  "postType": "text",
  "title": "读《静夜思》有感",
  "content": "床前明月光，疑是地上霜...",
  "tags": "唐诗,李白,赏析",
  "mediaUrls": []
}
```

### 8.1 举报与私信

| 方法 | 路径                                       | 说明               | 认证 |
| :--- | :----------------------------------------- | :----------------- | :--- |
| POST | `/interactions/posts/{postId}/report`      | 举报内容           | 是   |
| GET  | `/interactions/notifications`              | 通知列表           | 是   |
| PUT  | `/interactions/notifications/{id}/read`    | 标记通知已读       | 是   |
| PUT  | `/interactions/notifications/read-all`     | 全部标记已读       | 是   |
| GET  | `/interactions/notifications/unread-count` | 未读通知数         | 是   |
| GET  | `/messages/conversations`                  | 会话列表           | 是   |
| GET  | `/messages/conversations/{userId}`         | 与某用户的消息记录 | 是   |
| POST | `/messages/send`                           | 发送私信           | 是   |

## 9. 个人中心模块

| 方法 | 路径                            | 说明         | 认证 |
| :--- | :------------------------------ | :----------- | :--- |
| GET  | `/users/me/creations`           | 我的创作     | 是   |
| GET  | `/users/me/records`             | 学习记录     | 是   |
| GET  | `/users/me/plans`               | 学习计划     | 是   |
| POST | `/users/me/plans`               | 创建学习计划 | 是   |
| GET  | `/users/me/rankings`            | 区域排行榜   | 是   |
| GET  | `/points/balance`               | 积分余额     | 是   |
| GET  | `/points/logs`                  | 积分流水     | 是   |
| GET  | `/shop/items`                   | 积分商城商品 | 是   |
| POST | `/shop/items/{itemId}/exchange` | 积分兑换     | 是   |

### 9.1 学习计划与记录

| 方法   | 路径                       | 说明         | 认证 |
| :----- | :------------------------- | :----------- | :--- |
| GET    | `/users/me/plans`          | 学习计划列表 | 是   |
| POST   | `/users/me/plans`          | 创建学习计划 | 是   |
| PUT    | `/users/me/plans/{planId}` | 更新学习计划 | 是   |
| DELETE | `/users/me/plans/{planId}` | 删除学习计划 | 是   |
| GET    | `/users/me/records`        | 学习记录     | 是   |
| GET    | `/users/me/records/stats`  | 学习统计     | 是   |

### 9.2 反馈与成就

| 方法 | 路径                     | 说明         | 认证 |
| :--- | :----------------------- | :----------- | :--- |
| POST | `/feedback`              | 提交意见反馈 | 是   |
| GET  | `/feedback`              | 我的反馈列表 | 是   |
| GET  | `/users/me/achievements` | 成就徽章     | 是   |

### 9.3 用户设置

| 方法 | 路径                 | 说明         | 认证 |
| :--- | :------------------- | :----------- | :--- |
| GET  | `/users/me/settings` | 获取用户设置 | 是   |
| PUT  | `/users/me/settings` | 更新用户设置 | 是   |

## 10. 全站搜索模块

| 方法 | 路径              | 说明                            | 认证 |
| :--- | :---------------- | :------------------------------ | :--- |
| GET  | `/search`         | 全站搜索（诗词/用户/创作/互动） | 是   |
| GET  | `/search/suggest` | 搜索联想                        | 是   |
| GET  | `/search/history` | 搜索历史                        | 是   |

## 11. 管理后台模块（Admin）

| 方法   | 路径                            | 说明          | 认证  |
| :----- | :------------------------------ | :------------ | :---- |
| GET    | `/admin/users`                  | 用户列表      | ADMIN |
| PUT    | `/admin/users/{userId}/status`  | 禁用/启用用户 | ADMIN |
| GET    | `/admin/users/{userId}`         | 用户详情      | ADMIN |
| GET    | `/admin/posts`                  | 内容审核列表  | ADMIN |
| PUT    | `/admin/posts/{postId}/review`  | 审核内容      | ADMIN |
| GET    | `/admin/contests`               | 赛事管理      | ADMIN |
| POST   | `/admin/contests`               | 创建赛事      | ADMIN |
| PUT    | `/admin/contests/{contestId}`   | 编辑赛事      | ADMIN |
| DELETE | `/admin/contests/{contestId}`   | 删除赛事      | ADMIN |
| GET    | `/admin/questions`              | 题库管理      | ADMIN |
| POST   | `/admin/questions`              | 添加题目      | ADMIN |
| PUT    | `/admin/questions/{questionId}` | 编辑题目      | ADMIN |
| DELETE | `/admin/questions/{questionId}` | 删除题目      | ADMIN |
| GET    | `/admin/dashboard`              | 数据看板      | ADMIN |

## 12. 错误码定义

| Code | 含义           | 场景                |
| :--- | :------------- | :------------------ |
| 200  | 成功           | 通用                |
| 400  | 请求参数错误   | 参数校验失败        |
| 401  | 未认证         | Token缺失/过期/无效 |
| 403  | 无权限         | 角色不匹配          |
| 404  | 资源不存在     | 查不到记录          |
| 409  | 资源冲突       | 重复报名/重复点赞   |
| 429  | 请求过于频繁   | 限流触发            |
| 500  | 服务器内部错误 | 通用异常            |
| 1001 | 验证码错误     | 注册/登录验证码     |
| 1002 | 用户名已存在   | 注册                |
| 1003 | 手机号已注册   | 注册                |
| 2001 | 不在解锁范围内 | 地图城市解锁        |
| 2002 | 赛事未开始     | 诗词大会            |
| 2003 | 已报名         | 诗词大会            |
| 2004 | 积分不足       | 报名/兑换           |
| 2005 | 考试进行中     | 过级考试            |
| 2006 | 已兑换过该商品 | 积分商城            |
| 2007 | 学习计划冲突   | 学习计划            |
| 3001 | 内容已被删除   | 互动                |
| 3002 | 举报已处理     | 互动                |

## 13. 待决策事项

1. 图片/音频上传：直传OSS vs 后端中转？
2. WebSocket连接认证：Token放Header还是URL参数？
3. 搜索接口：当前按标签/关键词模糊搜索，是否引入ES？
4. 实时排名推送频率：每秒 vs 每5秒 vs 答题完成后触发？
5. 管理后台接口是否单独base path `/admin/api/v1` 还是统一 `/api/v1/admin`？
6. 飞花令多人房间的匹配超时阈值如何设定（建议4秒后自动扩展关键词）？
7. 退出对局扣分比例如何设定（建议20积分/次）？
8. 免票景点任务数量与难度如何设定？