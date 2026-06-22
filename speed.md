# 验收速查表 — 功能 → 代码位置

## 系统功能总览（13个功能模块）

| 序号 | 功能 | 用户 | 管理员 |
|------|------|:----:|:------:|
| ① | 注册/登录 | ✅ | — |
| ② | 首页浏览搜索物品 | ✅ | — |
| ③ | 物品详情 + 图片预览 | ✅ | — |
| ④ | 发布物品（含重复校验） | ✅ | — |
| ⑤ | 编辑/删除物品 | ✅ | — |
| ⑥ | 认领申请（四重校验） | ✅ | — |
| ⑦ | 物主处理认领（确认归还/拒绝） | ✅ | — |
| ⑧ | 我的认领 + 我的发布 | ✅ | — |
| ⑨ | 个人中心 + 信誉分 | ✅ | — |
| ⑩ | 消息通知 | ✅ | — |
| ⑪ | 认领审核 + 评价 + 信誉联动 | — | ✅ |
| ⑫ | 物品/分类/用户管理 | — | ✅ |
| ⑬ | 自动过期定时任务 | 系统 | 自动 |

---

## 老师问某个功能 → 直接打开这个文件

### ① 登录注册

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| JWT 令牌怎么生成的 | `security/TokenManager.java` | `createToken()` 方法 |
| 登录校验怎么写 | `service/impl/UserServiceImpl.java` | `login()` 方法 |
| 怎么拦截未登录请求 | `security/JwtAuthInterceptor.java` | `preHandle()` 方法 |
| 怎么区分 GET 公开 POST 需登录 | 同上 | `isPublicPath()` 方法 |

### ② 首页物品列表

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 三表 LEFT JOIN + 动态条件 | `resources/mapper/ArticleMapper.xml` | 第 31-58 行 `selectArticleList` |
| 分页怎么实现 | 同上 | 第 57 行 `LIMIT #{size} OFFSET #{offset}` |
| 按信誉分排序 | 同上 | 第 56 行 `ORDER BY u.reputation DESC` |

### ③ 物品详情

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 两表联查详情 | `resources/mapper/ArticleMapper.xml` | 第 20-28 行 `selectById` |
| 前端图片预览 | `views/article/ArticleDetail.vue` | `el-image` + `preview-src-list` |

### ④ 发布物品 + 重复校验

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 24h 重复检测 SQL | `resources/mapper/ArticleMapper.xml` | 第 140-147 行 `countRecentDuplicate` |
| 业务校验逻辑 | `service/impl/ArticleServiceImpl.java` | `publish()` 方法 |
| 30天有效期怎么设 | 同上 | `expiryTime = now + 30天` |

### ⑥ 认领申请（四重校验）

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 四重校验逻辑 | `service/impl/ClaimServiceImpl.java` | `apply()` 方法 |
| 防重复申请 SQL | `resources/mapper/ClaimMapper.xml` | 第 82-86 行 `countByUserAndArticle` |

### ⑦ 物主自主处理认领

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 物主批准逻辑 | `service/impl/ClaimServiceImpl.java` | `ownerApprove()` 方法 |
| 怎么校验是物主 | 同上 | `article.getPublisherId().equals(ownerId)` |
| 前端确认归还按钮 | `views/application/ClaimsToMe.vue` | `handleApprove()` |

### ⑪ 管理员审核 + 评价 + 信誉分

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 审核事务（批准） | `service/impl/ClaimServiceImpl.java` | `approve()` 方法 @Transactional |
| 管理员评价逻辑 | `controller/admin/AdminClaimController.java` | `endorse()` 方法 |
| 信誉分增减 SQL | `resources/mapper/UserMapper.xml` | `addReputation` |

### ⑩ 消息通知

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 怎么发送消息 | `service/impl/MessageServiceImpl.java` | `sendMessage()` |
| 未读数量查询 | `resources/mapper/MessageMapper.xml` | `countUnread` |
| 前端铃铛角标 | `layouts/MainLayout.vue` | `el-badge` |

### ⑫ 管理员管理

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 物品管理 + 下架 | `controller/admin/AdminArticleController.java` | `expire()` |
| 分类管理 CRUD | `controller/admin/AdminCategoryController.java` | 全部 |
| 用户管理 + 启用禁用 | `controller/admin/AdminUserController.java` | `toggleStatus()` |

### ⑬ 自动过期定时任务

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 定时扫描逻辑 | `schedule/ArticleExpireJob.java` | `execute()` 方法 |
| 批量过期 SQL | `resources/mapper/ArticleMapper.xml` | 第 150-156 行 `batchExpire` |
| 定时配置 | `config/SchedulerSetup.java` | `@EnableScheduling` |

### 图片上传

| 问什么 | 打开哪个文件 | 看哪行 |
|--------|-------------|--------|
| 上传接口 | `controller/FileController.java` | `upload()` 方法 |
| 文件类型校验 | 同上 | `validate()` 方法 |
| 前端 el-upload | `views/article/PostArticle.vue` | `el-upload` 组件 |

---

## 追问话术

### Q: "状态机怎么实现的？"

> 打开 `common/constant/ArticleState.java`，说："PENDING→CLAIMED/EXPIRED，枚举里写了 `canTransitionTo()` 方法做合法性校验，Service 层每次改状态前先调用这个方法。"

### Q: "@Transactional 用在哪？"

> 打开 `service/impl/ClaimServiceImpl.java`，指 `approve()` 或 `ownerApprove()` 方法上的 `@Transactional`，说："审核通过时要同时更新认领表、物品表、发消息三件事，必须原子执行。任何一步失败全部回滚。"

### Q: "前端权限怎么做的？"

> 打开 `router/guard.js`，说："路由守卫 `beforeEach` 三层判断：公开页放行、未登录跳转、管理员页面校验 `isAdmin`。后端 `RoleGuardInterceptor` 对 `/api/admin/**` 做第二层拦截。"

### Q: "前后端怎么联调的？"

> 打开 `vite.config.js`，说："开发环境 Vite 把 `/api` 和 `/uploads` 代理到 `localhost:8080`，前端请求不用跨域。Axios 拦截器自动在请求头注入 JWT Token，401 时自动跳登录。"

### Q: "你的项目有什么亮点？"

> "① 认领审核 @Transactional 原子操作 + 四重权限校验  
> ② 24h 重复发布检测 + 30天自动过期定时任务  
> ③ 信誉分系统：初始60分，认领成功+5，物主+2，举报-5，按分排序  
> ④ 物主可自主确认归还，不用等管理员  
> ⑤ 7张表全部手写 MyBatis XML SQL，零 MyBatis-Plus  
> ⑥ 图片上传 + 预览 + 证明材料全链路"
