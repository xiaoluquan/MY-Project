# 社团管理系统 - 前后端分离架构说明

## 项目概述

本项目采用**前后端分离架构**设计：
- **后端**：Spring Boot + MyBatis，提供 RESTful API
- **前端**：Vue 3 + Vite + Element Plus，单页应用

---

## 项目结构

```
MY-Project/
├── src/main/java/com/fanghs/association/    # 后端源码
│   ├── controller/                           # 控制器层
│   ├── service/                             # 服务层
│   ├── mapper/                              # 数据访问层
│   ├── bean/                                # 实体类
│   └── util/                                # 工具类
├── frontend/                                # 前端源码
│   └── src/
│       ├── views/                           # 页面组件
│       ├── components/                     # 公共组件
│       ├── lib/                             # 公共库（http.js）
│       └── router/                          # 路由配置
└── src/main/resources/
    └── mapper/                              # MyBatis XML 映射文件
```

---

## 核心模块说明

### 1. 认证授权模块

#### 后端实现
- **Shiro 配置**：[ShiroConfiguration.java](../src/main/java/com/fanghs/association/ShiroConfiguration.java)
- **用户控制器**：[UserController.java](../src/main/java/com/fanghs/association/controller/UserController.java)
  - `POST /api/user/login` - 用户登录
  - `POST /api/user/register` - 用户注册
  - `GET /api/user/me` - 获取当前用户信息
  - `POST /api/user/logout` - 用户登出

#### 前端实现
- **HTTP 拦截器**：[http.js](../frontend/src/lib/http.js)
  - 自动携带 Cookie
  - 统一错误处理（401 重定向登录页）
- **登录页**：[LoginView.vue](../frontend/src/views/LoginView.vue)
- **注册页**：[RegisterView.vue](../frontend/src/views/RegisterView.vue)

#### 认证流程
```
前端登录 → POST /api/user/login → Shiro认证 → 返回用户信息 + 角色
                                    ↓
                            存入 Session
                                    ↓
前端存储到 localStorage → 请求时携带 → 后端通过 session 验证
```

---

### 2. 社团管理模块

#### 后端实现
- **社团控制器**：[AssociationController.java](../src/main/java/com/fanghs/association/controller/AssociationController.java)
  - `GET /api/dept/tree` - 获取社团树形结构
  - `GET /api/dept/allclub` - 获取社团列表
  - `POST /api/dept/apply` - 申请加入社团
  - `POST /api/dept/add` - 申请创建社团
  - `GET /api/dept/associationInfo` - 获取社团详情
  - `PUT /api/dept/associationInfoUpdate` - 更新社团信息

- **社团服务**：[AssociationService.java](../src/main/java/com/fanghs/association/service/AssociationService.java)
- **社团 Mapper**：[AssociationMapper.java](../src/main/java/com/fanghs/association/mapper/AssociationMapper.java)
- **SQL 映射**：[AssociationMapper.xml](../src/main/resources/mapper/AssociationMapper.xml)

#### 前端实现
- **社团列表页**：[WelcomeView.vue](../frontend/src/views/WelcomeView.vue)
- **社团详情页**：[ClubDetailView.vue](../frontend/src/views/admin/ClubDetailView.vue)
- **管理后台社团页**：[ClubView.vue](../frontend/src/views/admin/ClubView.vue)

---

### 3. 活动管理模块

#### 后端实现
- **活动控制器**：[ActivityController.java](../src/main/java/com/fanghs/association/controller/ActivityController.java)
  - `GET /api/activity/list` - 获取活动列表
  - `POST /api/activity/join` - 申请参加活动
  - `POST /api/activity/add` - 创建活动
  - `GET /api/activity/apply` - 获取活动申请列表
  - `PUT /api/activity/apply_agree` - 同意活动申请
  - `PUT /api/activity/apply_refuse` - 拒绝活动申请

- **活动服务**：[ActivityService.java](../src/main/java/com/fanghs/association/service/ActivityService.java)
- **活动 Mapper**：[ActivityMapper.java](../src/main/java/com/fanghs/association/mapper/ActivityMapper.java)
- **SQL 映射**：[ActivityMapper.xml](../src/main/resources/mapper/ActivityMapper.xml)

#### 前端实现
- **活动管理页**：[ActivityView.vue](../frontend/src/views/admin/ActivityView.vue)

---

### 4. 申请审批模块

#### 后端实现
- **申请控制器**：[ApplyController.java](../src/main/java/com/fanghs/association/controller/ApplyController.java)
  - `GET /api/apply/club_apply` - 获取加入社团申请列表
  - `PUT /api/apply/agree` - 同意申请
  - `PUT /api/apply/agree_all` - 批量同意
  - `PUT /api/apply/disagree` - 拒绝申请

- **申请服务**：[JoinAssociationService.java](../src/main/java/com/fanghs/association/service/JoinAssociationService.java)
- **申请 Mapper**：[JoinAssociationMapper.java](../src/main/java/com/fanghs/association/mapper/JoinAssociationMapper.java)
- **SQL 映射**：[JoinAssociationMapper.xml](../src/main/resources/mapper/JoinAssociationMapper.xml)

#### 前端实现
- **申请管理页**：[ApplyView.vue](../frontend/src/views/admin/ApplyView.vue)
- **我的社团页**：[UserClubView.vue](../frontend/src/views/admin/UserClubView.vue)

---

### 5. 消息通知模块

#### 后端实现
- **消息控制器**：[MessageController.java](../src/main/java/com/fanghs/association/controller/MessageController.java)
  - `GET /api/message/list` - 获取消息列表

- **消息服务**：[MessageService.java](../src/main/java/com/fanghs/association/service/MessageService.java)
- **消息 Mapper**：[MessageMapper.java](../src/main/java/com/fanghs/association/mapper/MessageMapper.java)
- **SQL 映射**：[MessageMapper.xml](../src/main/resources/mapper/MessageMapper.xml)

#### 前端实现
- **消息管理页**：[MessageView.vue](../frontend/src/views/admin/MessageView.vue)

---

### 6. AI 问答模块

#### 后端实现
- **AI 控制器**：[AiChatController.java](../src/main/java/com/fanghs/association/controller/AiChatController.java)
  - `POST /api/ai/chat` - AI 对话接口

#### 前端实现
- **AI 问答页**：[AiChatView.vue](../frontend/src/views/AiChatView.vue)

---

### 7. 统计分析模块

#### 后端实现
- **欢迎页控制器**：[WelcomeController.java](../src/main/java/com/fanghs/association/controller/WelcomeController.java)
  - `GET /api/welcome/stats` - 获取系统统计数据（社团总数、活动总数、用户总数、申请总数）
  - `GET /api/welcome/clublist` - 获取社团列表
  - `GET /api/welcome/club/{id}` - 获取社团详情
  - `GET /api/welcome/clubactivity/{id}` - 获取社团活动
  - `GET /api/welcome/myclubs` - 获取用户加入的社团

#### 前端实现
- **管理后台首页**：[AdminHomeView.vue](../frontend/src/views/admin/AdminHomeView.vue)

---

### 8. 管理后台布局

- **管理后台 Layout**：[Layout.vue](../frontend/src/views/admin/Layout.vue)
- **路由配置**：[router/index.js](../frontend/src/router/index.js)

---

## API 响应格式

所有 API 返回统一格式：

```json
{
  "code": 200,
  "msg": "success",
  "data": { ... }
}
```

错误响应：
```json
{
  "code": 401,
  "msg": "未登录",
  "data": null
}
```

---

## 前端路由说明

| 路径 | 组件 | 说明 |
|------|------|------|
| `/` | WelcomeView | 主页（社团列表） |
| `/ai-chat` | AiChatView | AI 问答 |
| `/login` | LoginView | 登录页 |
| `/register` | RegisterView | 注册页 |
| `/club/:id` | ClubDetailView | 社团详情页 |
| `/admin` | Layout | 管理后台框架 |
| `/admin/club` | ClubView | 社团管理 |
| `/admin/activity` | ActivityView | 活动管理 |
| `/admin/apply` | ApplyView | 申请管理 |
| `/admin/message` | MessageView | 消息管理 |
| `/admin/user` | UserClubView | 我的社团 |

---

## 技术栈

### 后端
- Spring Boot 2.7
- Apache Shiro（认证授权）
- MyBatis（数据访问）
- Beetl（模板引擎，仅后台部分使用）
- MySQL（数据库）

### 前端
- Vue 3（框架）
- Vite（构建工具）
- Vue Router（路由）
- Element Plus（UI 组件库）
- Axios（HTTP 客户端）

---

## 开发运行

### 后端启动
```bash
cd MY-Project
./mvnw spring-boot:run
```

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

### 接口访问
前端开发环境通过 Vite 代理访问后端 API：`/api` → `http://localhost:8080/api`
