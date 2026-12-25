# 校园二手交易平台

一个前后端分离的校园闲置物品交易平台，包含**普通用户端**（浏览、发布、下单、聊天）与**后台管理端**（内容审核、用户管理、数据统计）。

- 后端：Spring Boot 3.3.5 + MyBatis-Plus + MySQL + Redis + JWT + WebSocket
- 前端：Vue 3 + Vite 5 + Element Plus + Pinia + Vue Router + ECharts

---

## 功能特性

### 用户端

| 模块 | 说明 |
| --- | --- |
| 登录 / 注册 | 账号密码登录，JWT 双令牌（访问令牌 + 刷新令牌），自动续期 |
| 首页 | 轮播图、公告、分类入口、商品推荐 |
| 商品浏览 | 按分类 / 关键词 / 价格等条件分页浏览，查看详情 |
| 发布 / 编辑商品 | 多图上传（最多 5MB / 张）、成色、价格、原价、所在地区 |
| 我的发布 | 管理自己发布的商品：编辑、上下架、删除 |
| 收藏 | 收藏 / 取消收藏商品，查看收藏列表 |
| 收货地址 | 增删改查地址，设置默认地址 |
| 订单 | 确认订单 → 下单 → 付款 → 发货 → 确认收货 / 取消订单；订单保存商品与地址快照 |
| 站内聊天 | 基于 WebSocket 的实时私聊，支持文本 / 图片消息、会话列表、未读计数 |
| 平台公告 | 查看已发布公告及置顶公告 |

### 管理端

| 模块 | 说明 |
| --- | --- |
| 公告管理 | 新增、编辑、删除（批量）、发布、置顶 |
| 轮播图管理 | 新增、编辑、删除（批量） |
| 分类管理 | 新增、编辑、删除（批量）、显示 / 隐藏、排序 |
| 商品管理 | 分页查询全部商品、管理员强制下架 |
| 用户管理 | 分页查询、查看详情、编辑、禁用 / 启用、重置密码、删除 |
| 管理员管理 | 仅超级管理员可访问：新增、编辑、角色调整、启用 / 禁用、重置密码、删除 |
| 数据统计 | 仪表盘指标、订单趋势、分类占比等可视化图表 |

---

## 技术栈

### 后端

| 技术 | 版本 / 说明 |
| --- | --- |
| Java | 17 |
| Spring Boot | 3.3.5（Web、Validation、WebSocket、Data Redis） |
| MyBatis-Plus | 3.5.7（`mybatis-plus-spring-boot3-starter`） |
| MySQL | 5.7 / 8.0，库名 `secondhand` |
| Redis | 存储 Token、在线状态、未读消息等 |
| JWT | jjwt 0.11.5 |
| Hutool | 5.8.32（BCrypt 密码加密等） |
| Lombok | 简化实体类代码 |

### 前端

| 技术 | 版本 / 说明 |
| --- | --- |
| Vue | 3.5 |
| Vite | 5.4 |
| Vue Router | 4.5（history 模式，含登录 / 角色路由守卫） |
| Pinia | 2.3（用户状态、聊天状态） |
| Element Plus | 2.9 + 图标库 |
| Axios | 1.7（统一封装、自动携带 Token、401 自动刷新重试） |
| ECharts | 6.x（管理端统计图表） |

---

## 项目结构

```text
secondhand/
├── pom.xml                          # 后端 Maven 配置
├── sql/
│   └── secondhand.sql               # 数据库初始化脚本（建库、10 张表、分类初始数据）
├── files/                           # 本地图片上传目录（运行时生成，已加入 .gitignore）
├── src/main/
│   ├── java/com/example/secondhand/
│   │   ├── SpringbootApplication.java
│   │   ├── common/                  # 统一响应 Result、业务异常、全局异常处理
│   │   ├── config/                  # Web MVC、图片资源映射、WebSocket、MyBatis-Plus 配置
│   │   ├── constant/                # 商品 / 订单 / 聊天状态常量
│   │   ├── controller/              # REST 接口（用户端 + Admin 管理端）
│   │   ├── dto/                     # request / response 数据传输对象
│   │   ├── entity/                  # 数据库实体
│   │   ├── mapper/                  # MyBatis-Plus Mapper
│   │   ├── security/                # JWT 过滤器、登录 / 账号类型 / 管理员角色拦截器、TokenService
│   │   ├── service/ & service/impl/ # 业务逻辑
│   │   ├── utils/                   # JWT 工具类
│   │   └── websocket/               # 聊天 WebSocket 处理器、握手鉴权、会话管理
│   └── resources/
│       ├── application.yml          # 应用配置
│       └── mapper/                  # 自定义 SQL（ChatMapper.xml、StatisticsMapper.xml）
└── web/                             # 前端工程
    ├── package.json
    ├── vite.config.js               # 开发代理 /api、/files、/ws → localhost:8080
    └── src/
        ├── api/                     # 接口封装
        ├── components/              # 通用组件（商品卡片、图片上传等）
        ├── layout/                  # 用户端 / 管理端布局
        ├── router/                  # 路由表与守卫
        ├── store/                   # Pinia 状态
        ├── styles/                  # 全局样式
        ├── utils/                   # Axios 封装、WebSocket 工具、字典
        └── views/                   # 页面（user/ 用户端、admin/ 管理端）
```

---

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 5.7 / 8.0
- Redis 6+
- Node.js 18+ 与 npm

### 2. 初始化数据库

执行初始化脚本，会自动创建 `secondhand` 数据库、10 张表以及商品分类初始数据：

```bash
mysql -u root -p < sql/secondhand.sql
```

表说明：

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 普通用户 |
| `sys_admin` | 管理员（角色：`admin` / `super_admin`） |
| `type` | 商品分类 |
| `goods` | 闲置商品 |
| `address` | 收货地址 |
| `orders` | 订单（含商品、地址快照） |
| `collect` | 收藏 |
| `chat` | 聊天消息 |
| `notice` | 平台公告 |
| `banner` | 轮播图 |

### 3. 配置后端

配置文件位于 `src/main/resources/application.yml`，关键项如下：

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/secondhand?...
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:}
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
      password: ""

jwt:
  secret: ${JWT_SECRET:dev-only-change-me}   # 生产环境务必通过环境变量替换
  access-expire-minutes: 120
  refresh-expire-days: 7

upload:
  path: D:/IDEA_File/secondhand/files/        # 图片上传的本机目录，建议改成自己的绝对路径
  base-url: /files/                           # 图片访问 URL 前缀
```

数据库账号密码、JWT 密钥均支持通过环境变量 `DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 覆盖。

### 4. 启动后端

```bash
# 项目根目录执行
mvn spring-boot:run
```

或直接运行 `com.example.secondhand.SpringbootApplication`。后端启动在 `http://localhost:8080`。

### 5. 启动前端

```bash
cd web
npm install
npm run dev
```

前端启动在 `http://localhost:5173`，开发代理会把 `/api`（去掉前缀）、`/files`、`/ws` 转发到后端 `8080` 端口。

### 6. 准备管理员账号

初始化脚本只包含分类数据，**没有预置管理员账号**，需要手动向 `sys_admin` 插入一条记录（密码需为 BCrypt 加密后的值）：

```sql
-- 密码使用 Hutool 的 BCrypt.hashpw("你的密码") 生成，例如：
INSERT INTO sys_admin (username, password, nickname, role, status)
VALUES ('admin', '<BCrypt 加密后的密码>', '超级管理员', 'super_admin', 0);
```

> 提示：也可以先在前端注册一个普通用户，将其 `sys_user.password` 字段的 BCrypt 密文复制到 `sys_admin.password`（前提是两边密码一致），再自行调整昵称和角色。

### 7. 访问系统

| 入口 | 地址 |
| --- | --- |
| 用户端 | http://localhost:5173/ |
| 管理端 | http://localhost:5173/admin |
| 后端接口 | http://localhost:8080 |

---

## 认证与权限设计

- **登录**：`POST /login`（或 `/login/user`），通过请求体中的 `accountType` 区分 `USER` / `ADMIN`。
- **双令牌**：登录返回 `accessToken`（默认 120 分钟）与 `refreshToken`（默认 7 天，存 Redis）；前端 Axios 拦截器在 `code === 401` 时自动调用 `/login/refresh` 刷新并重试原请求一次，失败则强制下线。
- **后端拦截器**（按顺序执行）：
  1. `LoginInterceptor`：校验 JWT 是否有效、登录态是否存在；
  2. `AccountTypeInterceptor`：校验 `@RequireAccountType`，区分用户接口 / 管理员接口；
  3. `AdminRoleInterceptor`：校验 `@RequireAdminRole`，例如管理员管理仅限 `super_admin`。
- **白名单**（无需登录）：`/login/**`、`/user/register`、`/error`、`/files/**`、`/banner/list`、`/type/list`、`/goods/page`、`/goods/detail/*`、`/ws/**`。
- **前端守卫**：`meta.requiresAuth` 控制登录、`meta.accountType` 控制用户 / 管理员入口、`meta.superAdmin` 控制超级管理员页面。
- **响应约定**：所有接口 HTTP 状态码均为 200，业务结果看响应体：

```json
{ "code": 200, "msg": "success", "data": {} }
```

- **WebSocket 聊天**：连接 `/ws/chat`，握手阶段校验用户 Token；支持文本 / 图片消息、会话列表、未读计数与已读标记。开发环境允许来源为 `http://localhost:5173` 与 `http://127.0.0.1:5173`（见 `WebSocketConfig`）。

---

## 主要接口概览

> 前端统一以 `/api` 为前缀，经 Vite 代理重写后转发至后端。

| 模块 | 路径前缀 | 代表接口 |
| --- | --- | --- |
| 认证 | `/login` | `POST /login`、`POST /login/refresh`、`POST /login/logout`、`GET /login/current` |
| 用户 | `/user` | `POST /user/register` |
| 商品分类 | `/type`、`/admin/type` | `GET /type/list`、`GET /admin/type/page` 等 |
| 商品 | `/goods`、`/admin/goods` | `GET /goods/page`、`POST /goods`、`PUT /goods/{id}/status`、`GET /goods/my/page` |
| 收藏 | `/collect` | `POST /collect/{goodsId}`、`DELETE /collect/{goodsId}`、`GET /collect/page` |
| 地址 | `/address` | `GET /address/list`、`POST /address`、`PUT /address/{id}/default` 等 |
| 订单 | `/order` | `POST /order`、`GET /order/my/buy/page`、`PUT /order/{id}/pay`、`PUT /order/{id}/ship` 等 |
| 聊天 | `/chat`、`/ws/chat` | `POST /chat/start`、`GET /chat/sessions`、`GET /chat/history`、WebSocket `/ws/chat` |
| 公告 | `/notice`、`/admin/notice` | `GET /notice/list`、`GET /notice/{id}`、公告增删改 / 发布 / 置顶 |
| 轮播图 | `/banner`、`/admin/banner` | `GET /banner/list`、`GET /admin/banner/page` 等 |
| 用户管理 | `/admin/user` | 分页、详情、编辑、状态、重置密码、删除 |
| 管理员管理 | `/admin/admin` | 分页、新增、编辑、角色、状态、重置密码、删除（仅超级管理员） |
| 数据统计 | `/admin/statistics` | `GET /admin/statistics/dashboard` |
| 文件上传 | `/upload` | `POST /upload/image` |

更多接口细节可直接查看 `controller` 包中的注解与参数校验。

---

## 注意事项

1. **上传目录**：`upload.path` 默认为 `D:/IDEA_File/secondhand/files/`，换机器部署时请修改为实际存在的目录；该目录已从 Git 忽略。
2. **生产环境安全**：务必通过环境变量设置强随机的 `JWT_SECRET` 与数据库密码，不要把真实凭据提交到仓库。
3. **WebSocket 跨域**：`WebSocketConfig` 中的允许来源目前写死为本地 5173 端口，部署到其他域名时需同步调整。
4. **开发 / 生产构建**：前端生产构建使用 `npm run build`，产物在 `web/dist/`；注意开发模式下依赖 Vite 代理转发，若前后端分开部署需自行配置反向代理（包括 `/api` 重写、`/files`、`/ws` 协议升级）。
5. **逻辑删除**：`sys_user`、`sys_admin`、`type`、`goods`、`address` 使用 `del_flag` 逻辑删除；公告、收藏、订单等为物理删除或业务状态流转。
6. **环境变量**：`DB_USERNAME`（默认 `root`）、`DB_PASSWORD`（默认空）、`JWT_SECRET`（默认 `dev-only-change-me`）。

---

## 开发约定

- 后端分层：`controller` → `service` → `mapper`；请求 / 响应使用 DTO，不直接暴露实体。
- 统一响应使用 `common.Result`，异常由 `GlobalExceptionHandler` 统一转换为业务码。
- 状态字段统一定义为常量（`GoodsConstants`、`OrderConstants`、`ChatConstants`），前端字典在 `web/src/utils/dict.js`。
- 前端路径别名 `@` 指向 `web/src`。
