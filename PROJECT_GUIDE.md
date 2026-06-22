# 校园失物招领管理系统 — 项目完整说明

> 课题三 | 前后端分离 | 2026 Web应用开发课程大作业

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [快速启动](#3-快速启动)
4. [功能介绍（按角色）](#4-功能介绍按角色)
5. [后端架构详解](#5-后端架构详解)
6. [前端架构详解](#6-前端架构详解)
7. [数据库设计](#7-数据库设计)
8. [核心业务逻辑](#8-核心业务逻辑)
9. [API 接口清单](#9-api-接口清单)
10. [验收要点提示](#10-验收要点提示)

---

## 1. 项目概述

本系统是一个**校园失物招领线上平台**，解决传统朋友圈/公告栏发布失物信息「传播范围有限、信息过期混乱、真伪无法核验、认领无流程」的痛点。

**核心业务闭环**：用户发布失物/拾物 → 其他用户浏览认领 → 管理员审核 → 物品状态自动流转 → 过期自动下架。

| 维度 | 说明 |
|------|------|
| 项目名称 | Lost-Found-sys |
| 包路径 | `com.whut.lostfoundsys` |
| 角色 | 普通用户(USER) + 管理员(ADMIN) |
| 数据表 | 7张（sys_user, goods_category, lost_article, claim_application, sys_message, operation_log, campus_bulletin） |
| 前后端通信 | RESTful API + JWT Bearer Token |
| 代码总量 | 62个Java文件 + 6个MyBatis XML + 17个Vue组件 + 13个JS模块 |

---

## 2. 技术栈

| 层 | 技术 | 版本 |
|----|------|------|
| **前端框架** | Vue3 (Composition API `<script setup>`) | 3.5.x |
| **前端路由** | Vue Router | 4.5.x |
| **状态管理** | Pinia | 2.2.x |
| **HTTP客户端** | Axios (拦截器链) | 1.7.x |
| **UI组件库** | Element Plus | 2.9.x |
| **构建工具** | Vite | 6.0.x |
| **后端框架** | Spring Boot | 3.3.5 |
| **ORM框架** | MyBatis（**纯手写XML SQL**） | 3.0.3 |
| **数据库** | MySQL | 8.0+ |
| **认证方案** | JWT (jjwt 0.12.3, HMAC-SHA256) | — |
| **密码加密** | BCrypt (spring-security-crypto) | — |

---

## 3. 快速启动

### 3.1 环境要求

- JDK 21 (`/opt/homebrew/opt/openjdk@21`)
- Maven 3.9+
- Node.js 18+
- MySQL 8.0+

### 3.2 启动步骤

```bash
# 第一步：导入数据库
mysql -u root -p < src/main/resources/sql/init.sql

# 第二步：修改数据库密码（如需要）
# 编辑 src/main/resources/application.yml 中的 spring.datasource.password

# 第三步：启动后端（端口 8080）
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
mvn spring-boot:run

# 第四步：启动前端（端口 5173，新终端窗口）
cd lost-found-web
npm install    # 仅首次需要
npm run dev
```

### 3.3 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `campus_admin` | `admin123` |
| 用户1 | `student01` | `123456` |
| 用户2 | `student02` | `123456` |

---

## 4. 功能介绍（按角色）

### 4.1 普通用户功能（10项）

| 序号 | 功能 | 说明 |
|------|------|------|
| ① | **注册** | 用户名+密码注册，BCrypt加密存储，含姓名/学号/学院 |
| ② | **登录** | JWT令牌登录，24小时有效，会话过期自动跳转登录页 |
| ③ | **首页浏览** | 分页展示待认领物品卡片，支持按类型（寻物/拾物）、分类、关键词、地点筛选 |
| ④ | **物品详情** | 查看完整描述、分类、地点、时间、联系方式 |
| ⑤ | **发布物品** | 发布寻物启事或拾物招领，含标题/分类/描述/地点/联系方式，自动设30天有效期 |
| ⑥ | **编辑/删除** | 仅发布者本人可编辑（已认领/已过期不可改），仅发布者/管理员可删除 |
| ⑦ | **认领申请** | 对他人待认领物品提交申请，填写≥10字认领说明，不可认领自己物品 |
| ⑧ | **我的认领** | 查看所有申请记录，展示审核状态（审核中/已批准/已驳回）及审核备注 |
| ⑨ | **我的发布** | 管理自己发布的物品，可按类型筛选，支持编辑和删除 |
| ⑩ | **个人中心** | 修改个人资料（姓名/手机/邮箱/学号/学院），修改密码（需验证原密码） |

### 4.2 管理员功能（5项）

| 序号 | 功能 | 说明 |
|------|------|------|
| ① | **数据概览** | 仪表盘展示物品总数、待审核认领数、注册用户数 |
| ② | **认领审核** | 查看待审核列表 → 批准(物品同步变更为已认领)/驳回，附审核备注 |
| ③ | **物品管理** | 全状态物品查询，可按关键词/类型/状态搜索，手动下架过期物品 |
| ④ | **分类管理** | 分类的增删改查，删除前检查是否有关联物品 |
| ⑤ | **用户管理** | 用户列表搜索（用户名/姓名/学号），启用/禁用非管理员用户 |

### 4.3 系统自动功能

| 功能 | 说明 |
|------|------|
| **24h重复检测** | 发布物品时自动检测最近24小时是否已有同标题同类物品 |
| **自动过期** | 每20分钟扫描一次，超过30天有效期的物品自动标记为"已过期" |
| **过期通知** | 物品过期时自动向发布者发送系统消息 |
| **状态流转保护** | 前端按钮根据物品状态动态显示/隐藏，后端拦截非法状态变更 |

---

## 5. 后端架构详解

### 5.1 目录结构（62个Java文件）

```
src/main/java/com/whut/lostfoundsys/
│
├── LostFoundSysApplication.java   ← 启动类，含 @MapperScan
│
├── config/                        ← Spring配置层（4个文件）
│   ├── WebConfig.java             CORS跨域 + 拦截器注册 + 静态资源
│   ├── SecurityBeans.java         BCryptPasswordEncoder Bean
│   └── SchedulerSetup.java        @EnableScheduling 启用定时任务
│
├── security/                      ← 安全组件层（5个文件）
│   ├── TokenManager.java          ★ JWT令牌生成(createToken) + 解析(parseToken) + 验证(isValid)
│   ├── JwtAuthInterceptor.java    ★ 认证拦截器：提取Bearer Token → 验证 → 设置UserContext
│   ├── RoleGuardInterceptor.java  ★ 角色拦截器：校验当前用户是否为ADMIN
│   ├── UserContext.java           ThreadLocal 持有当前请求用户信息
│   └── UserPrincipal.java         record: userId + username + roleType
│
├── common/                        ← 公共组件层（8个文件）
│   ├── result/
│   │   ├── ApiResult.java         ★ 统一响应包装 {code, message, data, timestamp}
│   │   └── PageView.java          分页视图 {records, total, page, size, totalPages}
│   ├── exception/
│   │   ├── AppException.java      业务异常(code+message)
│   │   ├── AuthException.java     认证异常(→401)
│   │   └── GlobalErrorHandler.java ★ @RestControllerAdvice 全局异常捕获
│   └── constant/
│       ├── ArticleState.java      物品状态枚举(PENDING/CLAIMED/EXPIRED) + 流转校验
│       └── ApplicationState.java  认领状态枚举(PENDING/APPROVED/REJECTED)
│
├── model/                         ← 数据模型层（14个文件）
│   ├── entity/                    ← 7个实体类（@Data，字段与表一一对应）
│   │   ├── SysUser.java          系统用户
│   │   ├── GoodsCategory.java    物品分类
│   │   ├── LostArticle.java      物品（含联表字段 categoryName, publisherName）
│   │   ├── ClaimApplication.java 认领申请（含联表字段 articleTitle, applicantName）
│   │   ├── SysMessage.java       系统消息
│   │   ├── OperationLog.java     操作日志
│   │   └── CampusBulletin.java   校园公告
│   ├── dto/                       ← 6个请求DTO（含 @Valid 校验注解）
│   │   ├── LoginForm.java        登录(@NotBlank username + password)
│   │   ├── RegisterForm.java     注册(@Size 长度校验)
│   │   ├── ArticlePostDTO.java   发布物品(@NotBlank type/title/locationInfo)
│   │   ├── ArticleQuery.java     列表查询(分页参数 page/size + 筛选字段)
│   │   ├── ClaimSubmitDTO.java   认领申请(@NotBlank @Size(min=10) claimReason)
│   │   ├── ReviewDecision.java   审核决定(decision + comment)
│   │   └── PasswordChangeDTO.java 修改密码(oldPassword + newPassword)
│   └── vo/                        ← 2个视图对象
│       ├── LoginResult.java      登录响应(token + username + roleType)
│       └── DashboardStats.java   统计概览(totalArticles/totalUsers/pendingClaims)
│
├── mapper/                        ← MyBatis Mapper接口层（6个文件）
│   ├── UserMapper.java           用户查询、插入、更新、统计
│   ├── CategoryMapper.java       分类CRUD + 关联物品计数
│   ├── ArticleMapper.java        物品CRUD + 动态条件查询 + 重复检测 + 批量过期
│   ├── ClaimMapper.java          认领CRUD + 待审核查询 + 防重复
│   ├── MessageMapper.java        消息插入 + 分页查询 + 未读计数 + 标记已读
│   └── LogMapper.java            操作日志插入
│
├── service/                       ← 业务接口层（6个文件）
│   ├── UserService.java
│   ├── CategoryService.java
│   ├── ArticleService.java       ★ 核心：发布(含重复校验) + 列表 + 编辑 + 删除
│   ├── ClaimService.java         ★ 核心：申请 + 审核通过/驳回(事务)
│   ├── MessageService.java
│   └── LogService.java
│
├── service/impl/                  ← 业务实现层（6个文件）★ 最重要
│   ├── UserServiceImpl.java      BCrypt密码验证 + JWT生成
│   ├── CategoryServiceImpl.java  删除时校验物品数量
│   ├── ArticleServiceImpl.java   ★ 重复检测 + 发布(30天有效期) + 状态保护 + 权限校验
│   ├── ClaimServiceImpl.java     ★ @Transactional 审核(物品+认领双表原子更新) + 四重权限
│   ├── MessageServiceImpl.java   消息发送/查询/标记已读
│   └── LogServiceImpl.java      操作日志记录
│
├── controller/                    ← REST控制器层（12个文件）
│   ├── AuthController.java       POST /api/auth/login, /register, GET /info
│   ├── ArticleController.java    GET/POST /api/articles/, PUT/DELETE /api/articles/{id}
│   ├── ClaimController.java      POST /api/applications, GET /my
│   ├── CategoryController.java   GET /api/categories
│   ├── UserProfileController.java GET/PUT /api/user/profile, PUT /password
│   ├── MessageController.java    GET /api/messages, /unread-count, /{id}/read
│   └── admin/                    ← 管理员专用（全部需 ADMIN 角色）
│       ├── AdminDashboardController.java  GET /api/admin/stats
│       ├── AdminClaimController.java      ★ GET pending, PUT review
│       ├── AdminArticleController.java    GET list, PUT expire
│       ├── AdminCategoryController.java   POST/PUT/DELETE categories
│       └── AdminUserController.java       GET users, PUT toggle-status
│
└── schedule/                      ← 定时任务
    └── ArticleExpireJob.java      ★ @Scheduled 每20分钟扫描过期物品 + 发送通知
```

### 5.2 MyBatis XML 映射文件（6个，全部手写SQL）

```
src/main/resources/mapper/
├── UserMapper.xml        动态WHERE搜索 + 分页 + 统计
├── CategoryMapper.xml    CRUD + 关联物品计数(子查询)
├── ArticleMapper.xml     ★ 最复杂：动态多条件WHERE + LEFT JOIN联表 + 24h重复子查询 + 批量过期UPDATE + 分页LIMIT OFFSET + 动态SET更新
├── ClaimMapper.xml       联表查询(物品+用户) + 待审核 + 防重复统计
├── MessageMapper.xml     分页 + 未读计数 + 标记已读
└── LogMapper.xml         插入日志
```

**XML SQL 特点**：全部使用 `<where>` + `<if>` 动态条件、`<set>` + `<if>` 动态更新、`LIMIT #{size} OFFSET #{offset}` 分页、`LEFT JOIN` 联表、子查询重复校验。

---

## 6. 前端架构详解

### 6.1 目录结构（30个文件）

```
lost-found-web/src/
│
├── main.js                    ← 入口：注册 Pinia + Element Plus + 路由守卫
├── App.vue                    ← 根组件：localStorage 恢复登录态
│
├── api/                       ← API 请求层（8个文件）
│   ├── http.js                ★ Axios实例：baseURL=/api, 请求拦截器自动注入Token, 响应拦截器统一错误处理(401→跳登录/403→权限提示/500→服务器异常)
│   ├── authApi.js             登录/注册/获取当前用户
│   ├── articleApi.js          物品列表/详情/发布/编辑/删除/我的发布
│   ├── applicationApi.js      认领申请/我的申请
│   ├── adminApi.js            管理后台全部接口（统计/审核/物品/分类/用户）
│   ├── categoryApi.js         分类列表
│   ├── userApi.js             个人资料/密码修改
│   └── messageApi.js          消息列表/未读数/标记已读
│
├── router/                    ← 路由层（2个文件）
│   ├── routes.js              路由表：公开路由(noAuth) + 用户路由 + 管理后台路由(adminOnly)
│   └── guard.js                ★ beforeEach 守卫：3条规则 → 公开放行 / 未登录跳转 / 非管理员拦截
│
├── stores/                    ← 状态管理（1个文件）
│   └── authStore.js           ★ Pinia Store：token/userInfo 持久化 localStorage, signIn/signUp/restoreSession/signOut
│
├── layouts/                   ← 布局组件（2个文件）
│   ├── MainLayout.vue         用户端布局：顶部导航栏 + 消息通知角标 + 用户下拉菜单 + 主内容区
│   └── DashboardShell.vue     管理端布局：暗色侧边栏 + 面包屑 + 管理菜单
│
├── utils/                     ← 工具（1个文件）
│   └── dictionary.js          常量字典：物品类型/状态/认领状态 的中文标签和 Element Plus Tag 颜色映射
│
└── views/                     ← 页面组件（17个文件）
    ├── auth/
    │   ├── SignIn.vue          登录页：渐变背景卡片 + 用户名/密码 + 表单校验 + 登录后跳转
    │   └── SignUp.vue          注册页：用户名/密码/确认密码/姓名/学号 + 自定义密码一致性校验
    ├── home/
    │   └── LandingPage.vue     ★ 首页：Banner + 搜索栏(关键词/分类/地点) + 类型Tab + 卡片网格 + 分页 + 骨架屏加载态 + 空状态
    ├── article/
    │   ├── ArticleDetail.vue   ★ 物品详情：描述信息 + 联系方式 + 申请认领对话框 + 按钮权限计算(自己/他人/管理员)
    │   ├── PostArticle.vue     发布页：类型单选 + 表单 + 分类下拉 + 日期选择 + 联系方式可选
    │   └── EditArticle.vue     编辑页：预填数据 + 仅修改标题/分类/描述/地点
    ├── application/
    │   └── MyApplications.vue  认领列表：表格 + 类型Tag + 状态Tag(颜色映射) + 审核备注
    ├── profile/
    │   ├── MyArticles.vue      我的发布：类型筛选 + 表格 + 编辑/删除(状态保护按钮)
    │   └── AccountInfo.vue     个人中心：资料编辑 + 密码修改(原密码/新密码/确认)两个卡片
    └── dashboard/
        ├── Overview.vue        统计卡片：el-statistic 物品数/待审核/用户数
        ├── ReviewClaims.vue    ★ 审核页：待审核表格 + 批准/驳回按钮 + 审核备注对话框
        ├── ManageArticles.vue  物品管理：搜索栏 + 全状态表格 + 手动下架按钮
        ├── ManageCategories.vue 分类管理：表格 + 新增/编辑对话框 + 删除确认
        └── ManageUsers.vue     用户管理：搜索 + 表格 + 启用/禁用切换
```

---

## 7. 数据库设计

### 7.1 7张数据表关系

```
sys_user (用户)
  │
  ├──[1:N]── lost_article (物品) ── publisher_id, claimant_id → sys_user.id
  │              │
  │              └──[1:N]── claim_application (认领) ── article_id, applicant_id, reviewer_id
  │
  ├──[1:N]── sys_message (消息) ── recipient_id → sys_user.id
  ├──[1:N]── campus_bulletin (公告) ── author_id → sys_user.id
  └──[1:1]── goods_category (分类) ── lost_article.category_id → goods_category.id

operation_log (日志) ── 独立表，记录所有关键操作
```

### 7.2 各表说明

| 表名 | 字段数 | 索引 | 外键 | 说明 |
|------|--------|------|------|------|
| `sys_user` | 12 | username(UK), role_type, academy | — | 用户信息，BCrypt密码，USER/ADMIN双角色 |
| `goods_category` | 5 | category_name(UK) | — | 物品分类（数码/证件/生活/图书/贵重/其他） |
| `lost_article` | 18 | type+state(联合), publisher_id, category_id, expiry_time, FULLTEXT(title,desc) | publisher→user, claimant→user, category→category | **核心表**：寻物/拾物信息 |
| `claim_application` | 10 | article_id, applicant_id, status | article→article, applicant→user, reviewer→user | 认领申请，含审核信息 |
| `sys_message` | 7 | recipient+read(联合) | recipient→user | 系统通知 |
| `operation_log` | 7 | operator_id, entity(联合) | — | 操作审计 |
| `campus_bulletin` | 7 | pinned, create_time | author→user | 校园公告 |

### 7.3 状态机

**物品状态 (article_state)**：
```
PENDING ──[管理员批准认领]──→ CLAIMED  (终态)
PENDING ──[超时/手动下架]──→ EXPIRED  (终态)
```

**认领状态 (apply_state)**：
```
PENDING ──[管理员批准]──→ APPROVED  (终态，同步更新物品→CLAIMED)
PENDING ──[管理员驳回]──→ REJECTED  (终态)
```

---

## 8. 核心业务逻辑

### 8.1 登录认证流程

```
用户输入用户名/密码
  → AuthController.login()
  → UserServiceImpl.login()
      ① 查数据库 SELECT * FROM sys_user WHERE username=?
      ② 检查账号状态 is_active=1
      ③ BCrypt.matches(明文, 密文)
      ④ TokenManager.createToken(userId, username, roleType)
         └─ JWT签名: HMAC-SHA256, payload={userId,username,roleType}, 24h过期
      ⑤ 返回 { token, username, nickname, roleType }
  → 前端 authStore.signIn() 存入 localStorage
  → 后续请求 Axios 拦截器自动注入 Authorization: Bearer <token>
```

### 8.2 物品发布与重复校验

```
用户填写表单 → ArticleController.publish()
  → ArticleServiceImpl.publish()
      ① ★ 重复检测:
         SELECT COUNT(*) FROM lost_article
         WHERE publisher_id=? AND article_type=? AND title=?
           AND create_time >= NOW() - INTERVAL 24 HOUR
         若 > 0 → 抛出 AppException("请勿重复发布")
      ② 构建实体，设定 expiry_time = now + 30天
      ③ INSERT INTO lost_article
      ④ 返回物品信息
```

### 8.3 认领申请与权限控制（四重校验）

```
用户点击"申请认领" → ClaimController.apply()
  → ClaimServiceImpl.apply()
      ① 第一重: 物品存在性 → articleMapper.selectById()
      ② 第二重: 非自物品 → publisherId != applicantId
      ③ 第三重: 可认领状态 → articleState == PENDING
      ④ 第四重: 无重复申请 → countByUserAndArticle() == 0
      ⑤ 全部通过 → INSERT claim_application
      ⑥ 发送通知给物品发布者
```

### 8.4 认领审核事务（核心难点）

```
管理员点击"批准" → AdminClaimController.review()
  → ClaimServiceImpl.approve()  ← @Transactional ★
      ┌──────────────────────────────────────────────┐
      │ ① 查询认领，校验 apply_state == PENDING       │
      │ ② 查询物品，校验 article_state == PENDING     │
      │ ③ UPDATE claim_application                   │
      │      SET apply_state='APPROVED',              │
      │          reviewer_id=?, review_time=now()     │
      │ ④ UPDATE lost_article                        │
      │      SET article_state='CLAIMED',             │
      │          claimant_id=?                        │
      │ ⑤ INSERT sys_message (通知申请人+发布者)       │
      └──────────────────────────────────────────────┘
      任一步失败 → 全部回滚
```

### 8.5 自动过期定时任务

```
@Scheduled(cron:"0 */20 * * * ?")  每20分钟执行
  → ArticleExpireJob.execute()
      ① SELECT * FROM lost_article
         WHERE article_state='PENDING' AND expiry_time <= NOW()
      ② 为每个过期物品的发布者发送 sys_message 通知
      ③ UPDATE lost_article SET article_state='EXPIRED'
         WHERE article_state='PENDING' AND expiry_time <= NOW()
```

---

## 9. API 接口清单

### 9.1 公开接口（无需登录）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 用户登录 → 返回JWT令牌 |
| POST | `/api/auth/register` | 用户注册 |
| GET | `/api/articles` | 首页物品列表（仅PENDING，分页+多条件筛选） |
| GET | `/api/articles/{id}` | 物品详情（联表查询） |
| GET | `/api/categories` | 全部分类列表 |

### 9.2 用户接口（需登录）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/auth/info` | 获取当前登录用户信息 |
| POST | `/api/articles` | 发布物品（含重复校验） |
| PUT | `/api/articles/{id}` | 编辑物品（仅发布者/管理员） |
| DELETE | `/api/articles/{id}` | 删除物品（仅发布者/管理员） |
| GET | `/api/articles/my` | 我的发布列表 |
| POST | `/api/applications` | 提交认领申请（四重校验） |
| GET | `/api/applications/my` | 我的认领列表 |
| GET | `/api/user/profile` | 获取个人资料 |
| PUT | `/api/user/profile` | 更新个人资料 |
| PUT | `/api/user/password` | 修改密码 |
| GET | `/api/messages` | 消息列表 |
| GET | `/api/messages/unread-count` | 未读消息数 |
| PUT | `/api/messages/{id}/read` | 标记单条已读 |
| PUT | `/api/messages/read-all` | 全部已读 |

### 9.3 管理员接口（需 ADMIN 角色）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/admin/stats` | 数据统计概览 |
| GET | `/api/admin/claims/pending` | 待审核认领列表 |
| PUT | `/api/admin/claims/{id}/review` | 审核认领（批准/驳回） |
| GET | `/api/admin/articles` | 全部物品列表（含全状态） |
| PUT | `/api/admin/articles/{id}/expire` | 手动下架物品 |
| POST | `/api/admin/categories` | 新增分类 |
| PUT | `/api/admin/categories/{id}` | 更新分类 |
| DELETE | `/api/admin/categories/{id}` | 删除分类 |
| GET | `/api/admin/users` | 用户列表 |
| PUT | `/api/admin/users/{id}/toggle-status` | 切换用户启用/禁用 |

---

## 10. 验收要点提示

### 10.1 对着评分标准说

| 评分项 (分值) | 你可以说的点 |
|--------------|-------------|
| **项目环境与规范 (10分)** | "前后端分离，目录分层清晰，Maven管理依赖，Vite构建前端，可直接启动无报错" |
| **数据库与MyBatis (20分)** | "7张表手写设计，外键关联完整，6个XML文件全部手写动态SQL，没有使用MyBatis-Plus，**所有多表查询、条件查询、统计查询都是手写XML**" |
| **核心业务功能 (30分)** | "5大核心难点全部实现：①认领审核事务 ②物品状态自动流转 ③24h重复检测 ④定时过期下架 ⑤四重认领权限控制；状态机按钮动态显示，前后端双重权限隔离" |
| **代码质量 (10分)** | "MVC分层，@Transactional事务，@RestControllerAdvice全局异常，ThreadLocal用户上下文，@Valid参数校验" |
| **文档 (30分)** | "报告含需求分析/数据库ER/核心代码说明/12张截图位，运行说明书清晰" |

### 10.2 演示流程建议

1. **登录页** → 展示注册/登录功能
2. **首页** → 展示搜索/筛选/卡片网格
3. **发布物品** → 强调24h重复校验
4. **物品详情** → 展示认领申请功能
5. **登录另一个账号** → 认领刚才的物品
6. **切换管理员** → 审核认领（展示事务性状态同步）
7. **管理后台** → 展示统计/物品管理/分类管理/用户管理
8. **我的认领** → 展示状态变化

### 10.3 可能被问到的问题

**Q：为什么没使用 MyBatis-Plus？**
A：课程明确要求手写 XML SQL，锻炼 SQL 能力。所有多表 JOIN、动态 WHERE、分页 LIMIT OFFSET 都是手写的。

**Q：JWT 过期后怎么处理？**
A：前端 Axios 拦截器捕获 401 → 清除 Token → 跳转登录页。后端 expire 时间设为 24 小时。

**Q：怎么防止一个人多次认领同一个物品？**
A：claim_application 表中查询 countByUserAndArticle()，同一用户对同一物品只能有一条申请。

**Q：审核通过后怎么保证物品状态同步更新？**
A：使用 @Transactional 注解，认领状态更新和物品状态更新在同一个数据库事务中，原子性执行。

**Q：物品过期是怎么实现的？**
A：发布时自动设定 expiry_time = 当前时间 + 30天。Spring @Scheduled 每20分钟扫描一次，将过期 PENDING 物品批量 UPDATE 为 EXPIRED 并发送通知。
