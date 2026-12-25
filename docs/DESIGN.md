# 校园二手交易平台 · 详细设计文档

> **项目代号**：`secondhand`
> **文档版本**：v2.0（2026-08-26 重写）
> **定位**：毕设 / 课程设计 / 个人作品 ——「能跑通即可，不堆复杂架构」
> **对应代码根**：`D:\IDEA_File\secondhand`

---

## 目录

0. [项目现状速览](#0-项目现状速览)
1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [系统架构](#3-系统架构)
4. [数据库设计](#4-数据库设计)
5. [基础功能设计（登录/注册/资料/改密）](#5-基础功能设计)
6. [业务模块设计（9 个功能模块）](#6-业务模块设计)
7. [创新功能设计（WebSocket 实时聊天）](#7-创新功能设计)
8. [创新功能设计（ECharts 数据统计）](#8-创新功能设计)
9. [接口设计（RESTful 约定）](#9-接口设计)
10. [前端设计](#10-前端设计)
11. [配置与部署](#11-配置与部署)
12. [分阶段实施计划](#12-分阶段实施计划)
13. [附录：常见坑与简化原则](#13-附录)

---

## 0. 项目现状速览

读完仓库后整理的事实，避免设计文档和代码对不上：

| 维度 | 现状 | 来源 |
| --- | --- | --- |
| 后端框架 | Spring Boot 3.3.5 + JDK 17 | `pom.xml` |
| ORM | MyBatis-Plus 3.5.7（`mybatis-plus-spring-boot3-starter`） | `pom.xml` |
| 通用包 | `Result`、`BusinessException`、`GlobalExceptionHandler` 已建 | `common/` |
| 配置 | MySQL / Redis / JWT（access 120min + refresh 7d）/ 文件上传 5MB 已配 | `application.yml` |
| Entity | 10 张表对应实体 **全部已建**（`Goods.images` 已用 `JacksonTypeHandler`） | `entity/` |
| Mapper | `SysAdminMapper` / `SysUserMapper` 已建（其它表待补） | `mapper/` |
| Controller / Service | `SysUserController.register()` 已实现；`LoginController`、`LoginServiceImpl` 仍是空壳 | `controller/`、`service/` |
| SQL | `sql/secondhand.sql` 已含 10 张建表 + 初始数据 `admin/123456`、`user/123456` | `sql/` |
| JWT / Redis 工具 | **未实现**（`pom.xml` 已引入依赖） | — |
| WebSocket | **未实现**（依赖已引） | — |
| 前端 | **未创建**（需新建 `web-admin/`、`web-user/` 两个 Vue3 工程） | — |

> **结论**：数据库 + 后端骨架到位；登录鉴权、业务模块、聊天、统计、前端都是待办。

---

## 1. 项目概述

### 1.1 一句话定位

面向**校园**的二手物品信息发布与沟通平台。学生发布闲置、买家下单、双方便捷聊天。

### 1.2 三种角色

| 角色 | 用谁登录 | 入口 | 数据表 |
| --- | --- | --- | --- |
| 普通用户（学生） | 用户账号 | 前台 `web-user/` | `sys_user` |
| 平台管理员 | 管理员账号 | 后台 `web-admin/` | `sys_admin` |
| 超级管理员 | 管理员账号（`role=super_admin`） | 后台 `web-admin/` | `sys_admin` |

> ⚠️ 需求图明确要求：「每个角色单独建表，角色字段存储在各自表中」 → **用户/管理员各一张表、各自一套登录接口**，前端**两个独立 SPA**互不混用。

### 1.3 功能清单（紧扣需求图）

- **基础**：登录、注册、个人信息修改、改密
- **业务**：公告、轮播图、分类、商品（CRUD）、收藏、地址、订单、用户/管理员管理、ECharts
- **创新**：WebSocket 实时聊天（在线状态 / 图片消息 / 未读 / 历史）

### 1.4 非功能性目标（够用即可）

- 单体部署、不上微服务
- 单机 MySQL + Redis 即可
- 后端启动 ≤ 30s；首屏 ≤ 2s（局域网）
- WS 端到端延迟 ≤ 500ms（同节点部署）

---

## 2. 技术栈

### 2.1 后端（已与需求图对齐）

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Spring Boot | 3.3.5 | 基座 |
| MyBatis-Plus | 3.5.7 | ORM（**必须 boot3 starter 版本**） |
| MySQL | 5.7 / 8.0 | 主库，初始化脚本见 `sql/secondhand.sql` |
| Redis | 7.x | token、在线、未读计数 |
| WebSocket | `spring-boot-starter-websocket` | 原生协议即可，不上 STOMP |
| JWT | jjwt 0.11.5 | 双 Token（access 120min + refresh 7d） |
| Hutool | 5.8.32 | BCrypt、雪花 ID、文件、日期 |
| Lombok | - | 简化 POJO |
| Validation | Jakarta | `@NotBlank` 等 |

### 2.2 前端（与需求图对齐）

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Vue | 3.4+ | `<script setup>` |
| Vue Router | 4 | history 模式 |
| Pinia | 2 | 状态管理 |
| Element Plus | 2.x | UI 组件库 |
| Axios | 1.x | HTTP，统一封装 |
| ECharts | 5.x | 统计图表 |
| Vite | 5 | 构建 |

### 2.3 工程

- JDK 17（推荐 21/24）
- Node 18+（推荐 24）
- Maven 3.8.1+
- IDEA 2024 / VSCode
- Navicat 16

---

## 3. 系统架构

### 3.1 整体架构

```
┌──────────────────────────────────────────────┐
│              浏览器（学生 / 管理员）            │
└──────────────────────────────────────────────┘
        │ HTTP                │ WS（仅前台用户用）
        ▼                     ▼
┌────────────────────┐  ┌─────────────────────┐
│ web-user（前台）    │  │  /ws/chat           │
│ web-admin（后台）   │  │  原生 WebSocket      │
└────────────────────┘  └─────────────────────┘
        │                       │
        └───────────┬───────────┘
                    ▼
┌──────────────────────────────────────────────┐
│   Spring Boot 3.3（Tomcat 10，端口 8080）      │
│   Controller → Service → Mapper(MP)          │
│   JwtFilter → 业务异常 → 统一返回 Result      │
└──────────────────────────────────────────────┘
        │                       │
        ▼                       ▼
  ┌──────────┐            ┌──────────┐
  │ MySQL    │            │ Redis    │
  │ secondhand│           │ token/状态│
  └──────────┘            └──────────┘
```

### 3.2 后端包结构（目标态）

```
com.example.secondhand
├── SpringbootApplication
├── common/               # ✅ 已有
│   ├── Result            # 统一返回
│   ├── BusinessException
│   └── GlobalExceptionHandler
├── config/               # 待补
│   ├── MybatisPlusConfig # 分页插件
│   ├── WebMvcConfig      # CORS + 静态资源 /upload/
│   ├── JwtFilter         # OncePerRequestFilter
│   ├── WebSocketConfig   # 注册 /ws/chat
│   └── RedisConfig       # 序列化器
├── security/             # 待补
│   ├── JwtUtil           # 创建/解析 token
│   ├── PasswordUtil      # BCrypt（用 Hutool）
│   └── LoginUser         # ThreadLocal 当前用户
├── controller/           # ✅ 部分，9 个模块待补
├── service / impl/       # ✅ 部分，业务逻辑待补
├── mapper/               # ✅ 2 个，其它待补
├── entity/               # ✅ 10 个全建好
├── dto/
│   ├── request/          # ✅ LoginRequest/RegisterRequest/RefreshTokenRequest
│   └── response/         # 待补：LoginResponse / GoodsVO / StatsVO …
└── websocket/            # 待补：Handler / SessionManager
```

### 3.3 前端目录（一个独立 SPA）

```
web-user/                 # 前台
├── src/
│   ├── api/              # axios + 各模块接口
│   ├── router/
│   ├── store/            # pinia: user / chat
│   ├── views/
│   │   ├── home/         # 首页 banner + 分类 + 推荐
│   │   ├── auth/         # 登录 / 注册
│   │   ├── goods/        # 列表 / 详情 / 发布 / 我的
│   │   ├── chat/         # 列表 / 会话
│   │   ├── order/        # 买到的 / 卖出的 / 详情
│   │   └── user/         # 个人中心 / 资料 / 改密 / 地址 / 收藏
│   ├── components/
│   │   ├── ChatWindow.vue   # WS 复用组件
│   │   ├── GoodsCard.vue
│   │   └── EChart.vue       # 图表复用
│   └── utils/
└── vite.config.js        # 代理 /api → :8080

web-admin/                # 后台（结构同上，views 换成运营视图）
```

---

## 4. 数据库设计

> SQL 已经写好（`sql/secondhand.sql`），下面只列设计要点和**约定**。**本节必须与 sql 文件保持一致**。

### 4.1 一览

| # | 表名 | 用途 | 关键字段 |
| --- | --- | --- | --- |
| 1 | `sys_user` | 用户 | `id, username(unique), password(BCrypt), nickname, avatar, phone, email, status` |
| 2 | `sys_admin` | 管理员 | `id, username(unique), password, role(super_admin/admin), status` |
| 3 | `type` | 分类 | `id, name, icon, sort, status, del_flag(0存在 1删除)` |
| 4 | `goods` | 闲置商品 | `id, user_id, type_id, title, price, original_price, images(JSON), condition_level, status, off_shelf_source, view_count, want_count, province/city/district, del_flag` |
| 5 | `address` | 收货地址 | `id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default` |
| 6 | `orders` | 订单 | `id, order_no, goods_id, goods_title/image(快照), buyer_id, seller_id, address_id, address_snapshot(JSON), price, status, remark` |
| 7 | `collect` | 收藏 | `id, user_id, goods_id, (user_id,goods_id) 联合 unique` |
| 8 | `chat` | 聊天 | `id, sender_id, receiver_id, goods_id(可空), content, msg_type, is_read` |
| 9 | `notice` | 公告 | `id, title, content, is_top, status` |
| 10 | `banner` | 轮播图 | `id, name, image` |

### 4.2 状态码字典（前后端硬性约定）

| 字段 | 含义 |
| --- | --- |
| `sys_user.status` / `sys_admin.status` | 0正常 1禁用 |
| `type.status` | 0显示 1隐藏 |
| `type.del_flag` / `goods.del_flag` | 0存在 1已删除（逻辑删除，实体 `@TableLogic`） |
| `goods.status` | 0在售 1已售出 2已下架 |
| `goods.off_shelf_source` | 0无下架 1用户下架 2管理员下架 |
| `goods.condition_level` | 1全新 2九成新 3八成新 4其他 |
| `orders.status` | 0待付款 1待发货 2待收货 3已完成 4已取消 |
| `chat.msg_type` | 0文本 1图片 |
| `chat.is_read` | 0未读 1已读 |
| `notice.status` | 0草稿 1已发布 |
| `sys_admin.role` | super_admin / admin |
| `address.is_default` | 0否 1是 |

### 4.3 索引要点（SQL 已含，复述方便排查）

- `sys_user.username UNIQUE`、`sys_admin.username UNIQUE`
- `type`：`(sort)`
- `goods`：`(user_id) (type_id) (status) (create_time)`，列表常用 `(status, create_time DESC)` 组合
- `orders`：`order_no UNIQUE`、`(buyer_id)`、`(seller_id)`、`(goods_id)`、`(status)`
- `chat`：`(sender_id)`、`(receiver_id)`、`(create_time)`（`goods_id` 字段暂无独立索引）
- `notice`：`(status, is_top)` 置顶列表查询
- `collect`：`(user_id, goods_id) UNIQUE` 防重复收藏，另有 `(goods_id)`

### 4.4 JSON 字段

只 `goods.images` 一处是 MySQL `JSON` 类型。在 entity 中已用 `@TableField(typeHandler = JacksonTypeHandler.class)` 双向转换（`List<String>` ↔ JSON 字符串）。

> 注意区分：`orders.address_snapshot` 是 `VARCHAR(500)` 存 JSON 字符串（快照语义），**不是** JSON 列，实体中按普通 `String` 处理即可。

---

## 5. 基础功能设计

### 5.1 登录（多角色）

**入口**

| 路径 | 谁用 | 备注 |
| --- | --- | --- |
| `POST /api/auth/login` | 同时接受用户 + 管理员登录 | 入参带 `role: "user" / "admin"`，据此路由到不同表 |
| `POST /api/auth/logout` | 双角色通用 | 把当前 token 加入 Redis 黑名单（剩余有效期 TTL） |
| `POST /api/auth/refresh` | 双角色通用 | 用 refresh 换新 access |

> 选一个方案的考虑：**前端只有一个登录页**用 `role` 字段区分最简单；后台登录页用一个独立路径 `/api/admin/login` 也行。本设计选**前者**（与需求图「每个角色单独建表 + 各自分开入口」不冲突：登录表分开，仅 API 路径统一），开发成本低。

**核心逻辑**

```text
login(req):
  1. role ∈ {user, admin} 决定查 sys_user 还是 sys_admin
  2. byUsername -> 拿到对象
  3. BCrypt.matches(req.password, u.password) 不通过 → 抛 密码错误 (40101)
  4. u.status == 1            → 抛 账号已禁用 (40102)
  5. JwtUtil.createAccess(uid, role)  # 120 min
     JwtUtil.createRefresh(uid, role) # 7 d
  6. Redis:
       token:access:<uid>  = access   (TTL 120m)
       token:refresh:<uid> = refresh  (TTL 7d)
       允许多端 → 用 List 存多 token
  7. update last_login_time
  8. return LoginResponse(access, refresh, profile-noPassword)
```

**返回示例**

```json
{
  "code": 200,
  "data": {
    "accessToken": "eyJ...",
    "refreshToken": "eyJ...",
    "role": "user",
    "profile": { "id": 1, "username": "zhang", "nickname": "...", "avatar": "..." }
  }
}
```

### 5.2 注册（仅用户端开放）

`POST /api/auth/register` body `{username, password, nickname?, phone?, email?}`

流程：用户名查重 → BCrypt 加密 → insert `sys_user` → 返回成功（不返回 token，让前端再走登录）。

> 管理员不开放注册，由数据库脚本初始化；后台 `super_admin` 可在「管理员管理」中创建普通 admin。

### 5.3 个人信息修改

- `GET  /api/user/profile`  拿当前用户
- `PUT  /api/user/profile`  body `{nickname, avatar, phone, email, gender}` —— **密码字段禁止通过此接口改**
- `GET  /api/admin/profile` / `PUT /api/admin/profile`   后台同理（不过 `profile` 字段集比 `sys_user` 少）

### 5.4 修改密码

- `POST /api/user/password` / `POST /api/admin/password` body `{oldPwd, newPwd}`
- 校验旧密码 → BCrypt 加密新密码 → update
- **成功后清空该用户 Redis 中所有 token**（强制下线）
- 新密码 ≥ 6 位（前端校验 + 后端再校验）

---

## 6. 业务模块设计

> 每个模块按「前台 API → 后台 API → 关键逻辑」三段式描述，控制粒度，避免过度设计。

### 6.1 公告模块（notice）

**前台**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/notice/page?page&size` | 分页（仅 `status=1`） |
| GET | `/api/notice/{id}` | 详情，`view_count++` |

**后台**

| 方法 | 路径 |
| --- | --- |
| GET | `/api/admin/notice/page?keyword&page&size&status` |
| POST | `/api/admin/notice` |
| PUT | `/api/admin/notice/{id}` |
| DELETE | `/api/admin/notice/{id}` |
| PUT | `/api/admin/notice/{id}/top?isTop=1`  置顶 |
| PUT | `/api/admin/notice/{id}/publish`      发布 / 草稿切换 |

### 6.2 轮播图模块（banner）

- 前台：`GET /api/banner/list`（仅 `status=0`，按 `sort` 升序）
- 后台：CRUD + 启用/禁用切换；图片走统一的 `/api/upload/image` 接口，返回 `{url: "/upload/xxx.jpg"}`

### 6.3 闲置物品分类模块（type）

- 前台：`GET /api/type/list`（首页导航 + 发布页选择）
- 后台：CRUD；`sort` 升序；可隐藏

### 6.4 闲置物品管理模块（goods）⭐ 核心

**前台 REST**

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/goods/page` | 否 | 列表，支持 `typeId / keyword / priceMin / priceMax / conditionLevel / sort(create_time DESC, price ASC) / page / size`；默认 `status=0` |
| GET | `/api/goods/{id}` | 否 | 详情 + `view_count++`（原子 +1） |
| POST | `/api/goods` | user | 发布 |
| PUT | `/api/goods/{id}` | user | **仅发布者可改** |
| PUT | `/api/goods/{id}/status` | user | 切 0 在售 / 2 已下架 |
| DELETE | `/api/goods/{id}` | user | 仅 `status∈{0,2}` 可删 |
| GET | `/api/goods/my` | user | 我发布的 |

**校验**

- `price > 0`、`title` ≤ 100 字
- `images` 1~9 张（数组，单张 ≤ 5MB 后端再校一次）
- 发布者必须 `= 当前登录用户 ID`

**筛选 SQL 思路**（MyBatis-Plus `QueryWrapper` 或 Lambda）

```text
status = 0
AND (type_id = ? OR ?)        -- typeId 可选
AND title LIKE CONCAT('%', ? , '%')   -- keyword
AND price BETWEEN ? AND ?
AND condition_level = ?
ORDER BY create_time DESC
```

### 6.5 商品收藏模块（collect）

- `POST /api/collect/{goodsId}`  **切换**（已收藏则取消），同一用户对同一商品唯一，靠 `UNIQUE(user_id, goods_id)` 保证
- `GET  /api/collect/page?page&size` 我的收藏，关联 `goods` 详情
- `DELETE /api/collect/{goodsId}` 等价于「取消收藏」

### 6.6 收货地址模块（address）

- `POST /api/address` / `PUT /api/address/{id}` / `DELETE /api/address/{id}` / `GET /api/address/list`
- `PUT /api/address/{id}/default` —— 事务内先 `is_default=0` 再置 1

### 6.7 商品订单模块（orders）⭐ 核心

**状态机**

```
待付款(0) ─支付→ 待发货(1) ─发货→ 待收货(2) ─确认收货→ 已完成(3)
   │                                              ↑
   └─────────────取消(4)──────────────────────────┘
```

**核心接口**

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/order/create` body `{goodsId, addressId, remark?}` | 创建订单 |
| GET  | `/api/order/{id}` | 详情 |
| GET  | `/api/order/page/buy` | 我买的（`buyer_id=me`） |
| GET  | `/api/order/page/sell` | 我卖的（`seller_id=me`） |
| PUT  | `/api/order/{id}/pay` | 模拟支付（待付款 → 待发货） |
| PUT  | `/api/order/{id}/ship` | 卖家发货（待发货 → 待收货） |
| PUT  | `/api/order/{id}/confirm` | 买家确认收货（待收货 → 已完成） |
| PUT  | `/api/order/{id}/cancel` | 取消（仅 `status=0`） |

**关键规则**

- **防超卖**：单一商品无库存概念。下单前执行 MyBatis-Plus 条件更新：

  ```java
  int rows = goodsMapper.update(null,
      new UpdateWrapper<Goods>()
          .eq("id", goodsId)
          .eq("status", 0)
          .set("status", 1));
  if (rows == 0) throw new BusinessException(50001, "商品已被别人抢走啦");
  ```

- **金额 / 地址快照**：创建时把 `price / goods_title / goods_image / address_snapshot(JSON)` 一并存进 `orders`，商品或地址后续修改不影响历史订单
- **买卖家身份校验**：发货必须是 seller、收货必须是 buyer、取消只能是买家且在待付款状态下

### 6.8 系统角色管理（用户 / 管理员）

**后台-用户管理**（任意管理员可见）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/user/page?keyword&status&page&size` | 列表 |
| GET | `/api/admin/user/{id}` | 详情 |
| PUT | `/api/admin/user/{id}/status?status=0/1` | 启用 / 禁用 |
| PUT | `/api/admin/user/{id}` | 改昵称 / 头像 / 手机 / 邮箱 |

> 不开放注册新用户、不提供删除（避免业务牵连）。

**后台-管理员管理**（**仅 super_admin 可见**）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/admin/page` | 列表 |
| POST | `/api/admin/admin` | 新增普通 admin |
| PUT | `/api/admin/admin/{id}/status` | 启用 / 禁用 |
| DELETE | `/api/admin/admin/{id}` | 删除普通 admin（不允许删 super_admin） |

### 6.9 ECharts 数据统计

详见 [§8](#8-创新功能设计echarts-数据统计)。

---

## 7. 创新功能设计（WebSocket 实时聊天）

需求图原话：「基于 websocket 实时沟通聊天、用户在线状态、图片消息发送、未读消息数量、历史消息数据（全部包含，并且实现）」

### 7.1 整体方案

```
A ——MSG(文本/图片)——> 服务端 ——入库 chat 表——> 查 B 是否在线
                                          │
                              ┌───────────┴───────────┐
                          在线                        离线
                            ↓                          ↓
                  推送 WS 帧 + unread+1     只入库 + unread+1
                                                  （下次拉历史补）
```

- 单节点原生 WebSocket，**暂不引入 RabbitMQ / Redis Pub-Sub**（多节点再说）
- 消息**先入库、后推送**，保证可追溯
- 在线状态、登录态、未读计数用 Redis

### 7.2 连接与鉴权

- 路径：`/ws/chat`
- 握手 URL：`ws://host:8080/ws/chat?token=<accessToken>`（token 走 query，方便浏览器连）
- `WebSocketHandshakeInterceptor`：
  1. 取出 token → `JwtUtil.parse`
  2. 校验 Redis `token:access:<uid>` 是否存在
  3. 将 `userId` / `role` 写入 `session.getAttributes()`

### 7.3 消息协议（前后端 JSON 约定）

**客户端 → 服务端**

```jsonc
// 文本消息
{ "type": "MSG", "toUserId": 2, "content": "你好", "msgType": 0 }
// 图片消息（content 是已上传好的 URL）
{ "type": "MSG", "toUserId": 2, "content": "/upload/abc.jpg", "msgType": 1 }
// 心跳
{ "type": "PING" }
// 我已读了与 peerId 的会话
{ "type": "READ", "peerId": 2 }
```

**服务端 → 客户端**

```jsonc
// 推送一条消息（送达 / 离线都推送，content 里补上 from/to、createTime、id）
{ "type": "MSG", "id": 1024, "fromUserId": 1, "toUserId": 2,
  "content": "...", "msgType": 0, "isRead": 0, "createTime": "2026-08-26 17:00:00" }
// 在线列表变化（登录 / 离线时推送给「最近会话过的人」即可）
{ "type": "ONLINE", "userIds": [1, 2, 5] }
// 已读回执
{ "type": "READ", "peerId": 2, "count": 3 }
// 应答心跳
{ "type": "PONG" }
// 错误
{ "type": "ERR", "code": 401, "msg": "token 已失效" }
```

### 7.4 会话管理（`WebSocketSessionManager`）

```java
@Component
public class WebSocketSessionManager {
    // userId -> 多端 session（手机 + PC）
    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();
    // sessionId -> userId
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    public void register(Long uid, WebSocketSession s) { /* ... */ }
    public void unregister(WebSocketSession s) { /* ... */ }
    public void sendTo(Long uid, Object payload) throws IOException { /* ... */ }
    public Set<Long> onlineUserIds() { return userSessions.keySet(); }
}
```

### 7.5 未读计数（Redis Hash）

- 写消息时 `HINCRBY unread:<toUserId> <fromUserId> 1`
- 进入会话（前端调 `READ` 消息）→ 服务端执行 `HDEL unread:<toUserId> <fromUserId>`
- 首页红点：`HGETALL unread:<me>` 汇总得出「会话级未读 + 总未读」

### 7.6 历史消息 / 会话列表（REST 补齐「聊天这部分」）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/chat/session/list` | 我的会话列表，按每个「对方 userId」聚合最后一条 + 该会话未读数 |
| GET | `/api/chat/history?peerId=&page=&size=` | 我和某个人的历史（游标分页，按 `create_time DESC`，前端从下往上翻） |
| PUT | `/api/chat/read/{peerId}` | 把对方发给我的全部标已读 |
| GET | `/api/chat/unread/count` | 当前用户总未读（用于顶部红点） |

历史消息 SQL：

```sql
SELECT * FROM chat
WHERE (sender_id = #{me} AND receiver_id = #{peer})
   OR (sender_id = #{peer} AND receiver_id = #{me})
ORDER BY create_time DESC
LIMIT #{offset}, #{size};
```

### 7.7 心跳 & 重连

- 客户端 25s 发 `PING`；服务端超时 60s 没收到则关
- 前端断线后**指数退避重连**（1s / 2s / 5s 上限）
- 重连成功后**立刻拉一次历史未读 + 在线列表**

### 7.8 「商品联系卖家」一键发起聊天

商品详情页提供「联系卖家」按钮：

- `POST /api/chat/quick?goodsId=&sellerId=` → 若无历史消息则在 chat 表写一条打招呼「我对您的【xxx】感兴趣」
- 自动跳到 `/chat/{sellerId}` 会话页

> 简化方案：第一次进来如果 session 是空，就用前端在本地发一条；更好的是后端落库（便于多端同步）。本设计选后者。

---

## 8. 创新功能设计（ECharts 数据统计）

需求图：「Echarts 统计饼图」。

### 8.1 后台 API

| 路径 | 返回 | ECharts 类型 |
| --- | --- | --- |
| `GET /api/admin/stats/overview` | `{userCount, goodsCount, orderCount, todayOrderCount, todayUserCount}` | 顶部数字卡片 |
| `GET /api/admin/stats/goods-trend?days=30` | `{dates:["08-01",...], counts:[…]}` | 折线图 |
| `GET /api/admin/stats/user-trend?days=30` | 同上 | 折线图 |
| `GET /api/admin/stats/order-status` | `[{name:"待付款",value:5},…]` | 饼图 |
| `GET /api/admin/stats/type-distribution` | 同上结构 | 饼图 |
| `GET /api/admin/stats/top-goods?limit=10` | `[{title, viewCount, wantCount}]` | 横向柱状图 |

### 8.2 关键 SQL

```sql
-- 近 30 天每日发布量
SELECT DATE(create_time) AS d, COUNT(*) AS c
FROM goods
WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
GROUP BY d ORDER BY d;

-- 订单状态分布
SELECT status AS name, COUNT(*) AS value FROM orders GROUP BY status;

-- 分类占比
SELECT t.name AS name, COUNT(g.id) AS value
FROM goods g LEFT JOIN type t ON g.type_id = t.id
WHERE g.status = 0
GROUP BY t.id, t.name;
```

### 8.3 前端用法

- 封装 `<EChart :option="..." />` 组件，内部 `echarts.init` + `setOption`，并在 `onUnmounted` 调 `dispose()`
- 后台首页只调 4~5 个接口，演示用 dashboard 一屏出 4 张图

---

## 9. 接口设计

### 9.1 统一返回

```jsonc
{ "code": 200, "msg": "success", "data": { … } }
{ "code": 40101, "msg": "密码错误", "data": null }
```

### 9.2 业务码规划

| 区间 | 含义 |
| --- | --- |
| 200 | 成功 |
| 400xx | 参数校验失败 |
| 40101 ~ 40199 | 鉴权失败（密码错、token 无效、被禁用） |
| 403xx | 无权限 |
| 500xx | 系统异常 |
| 60001+ | 业务异常（按模块细分） |

### 9.3 前缀约定

| 前缀 | 角色 |
| --- | --- |
| `/auth/*` | 双角色通用（登录/注册/退出/刷新） |
| `/admin/*` | 后台专用 |
| `/upload/*` | 文件上传（双角色共用） |
| 其它 `/*` | 前台用户 |

### 9.4 分页返回

```json
{
  "code": 200,
  "data": {
    "records": [ … ],
    "total": 123,
    "page": 1,
    "size": 10
  }
}
```

### 9.5 Axios 拦截器（前端）

- 请求拦截：自动注入 `Authorization: Bearer <access>`
- 响应拦截：401 → 跳登录；5001 → `ElMessage.error(msg)`；网络错统一提示
- **避免代码中每个接口单独处理错误**

---

## 10. 前端设计

### 10.1 前台路由（web-user）

```
/                    首页（轮播 + 分类 + 推荐）
/login  /register    登录 / 注册
/goods/list          商品列表（可按分类）
/goods/detail/:id    商品详情（含联系卖家）
/goods/publish       发布商品
/goods/my            我的发布
/order/buy           我买到的
/order/sell          我卖出的
/order/detail/:id    订单详情
/chat                聊天列表
/chat/:peerId        与某人的会话
/user                个人中心
/user/profile        资料
/user/password       修改密码
/user/address        收货地址
/user/collect        我的收藏
/notice              公告列表
/notice/:id          公告详情
```

### 10.2 后台路由（web-admin）

```
/admin/login
/dashboard         首页（数字卡片 + 4 张 ECharts）
/notice/list
/banner/list
/type/list
/goods/list
/user/list
/admin/list        （仅 super_admin 可见）
/profile
/password
```

### 10.3 路由守卫范式

```js
router.beforeEach((to, from, next) => {
  const u = useUserStore();
  if (to.meta.requiresAuth && !u.isLogin) return next({ path: '/login', query: { redirect: to.fullPath } });
  next();
});
```

> 后台守卫同理，并加 `requiresSuperAdmin` 元信息。

### 10.4 关键复用组件

| 组件 | 用途 |
| --- | --- |
| `ChatWindow.vue` | 聊天窗口，props `{peerId}`，内部维护 WS 连接 + 历史消息 + 已读 |
| `GoodsCard.vue` | 商品卡片（图、价、标题、地区） |
| `EChart.vue` | ECharts 包装，props `{option}` |
| `Uploader.vue` | 统一上传（头像 / 商品图 / 聊天图片），调 `/api/upload/image` |

### 10.5 状态管理（Pinia 至少两个 store）

- `useUserStore`：`token / accessToken / refreshToken / profile`
- `useChatStore`：当前 WS、`sessionList`、`unreadByPeer`、`onlineIds`

---

## 11. 配置与部署

### 11.1 本地三件套

```text
1) 启动 MySQL，建库 secondhand，导入 sql/secondhand.sql
2) 启动 Redis（默认 6379）
3) 后端：mvn spring-boot:run  → http://localhost:8080
4) 前台：cd web-user   && npm run dev  → http://localhost:5173
5) 后台：cd web-admin  && npm run dev  → http://localhost:5174
```

### 11.2 Vite 代理配置

```js
// vite.config.js
server: {
  port: 5173,
  proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
}
```

### 11.3 上传 / 文件

- 物理路径：`./upload/`（相对后端运行目录，与 `application.yml` 中 `upload.path` 一致）
- 访问前缀：`/upload/`（在 `WebMvcConfig` 里 `addResourceHandlers` 暴露）
- 单图 ≤ 5MB、字段限 9 张

### 11.4 生产部署

```bash
# 后端
mvn package
java -jar target/secondhand-1.0.0.jar

# 前台 / 后台
npm run build     # 产物在 dist/，Nginx try_files $uri $uri/ /index.html
```

---

## 12. 分阶段实施计划

> 每个阶段**结束都能跑通**，方便边写边演示。

| 阶段 | 内容 | 验收 |
| --- | --- | --- |
| **P0** | JwtUtil / JwtFilter / RedisConfig / 登录注册 / 改密 / 个人资料 | Postman：登录 → 拿 token → 调任意鉴权接口 |
| **P1** | 公告、轮播图、分类（CRUD）+ 上传接口 | 后台能管，前台能查 |
| **P2** | 商品 CRUD（发布 / 列表 / 详情 / 上下架）+ 上传图片 + 收藏 | 能发布商品并在前台列表中看到 |
| **P3** | 地址 + 订单（创建 / 支付 / 发货 / 收货 / 取消 + 防超卖） | 跑通下单全流程 |
| **P4** | 系统角色管理（用户列表 / 管理员列表） | 后台可禁用 |
| **P5** | ECharts 统计 6 个接口 + dashboard 4 图 | 后台首页图表渲染 |
| **P6** | WebSocket 聊天（含在线、未读、图片、历史） | 双窗口互发，图片在线接收 |
| **P7** | 联调、修 Bug、`npm run build` 通过、写运行手册 | 一键启动脚本 |

单人 1 周左右可完成主线（P0~P6）。

---

## 13. 附录

### 13.1 一些有意 **不做** 的事

- ❌ Spring Security（用 `OncePerRequestFilter` 手写鉴权即可，少一个依赖）
- ❌ STOMP / SockJS（原生的 `WebSocketHandler` 够用）
- ❌ RabbitMQ / Redis Pub-Sub（单节点）
- ❌ 图片走 OSS（本地 `upload/` 即可，Nginx 直连）
- ❌ 真实支付（写一个模拟的 `/pay/{id}` 路径）
- ❌ 商品多件库存（单件，状态机即可）
- ❌ 邮件 / 短信验证（避免引入第三方服务）

### 13.2 常见坑

1. **Spring Boot 3 必须用 `mybatis-plus-spring-boot3-starter`**，否则启动失败（pom 已正确）
2. **JSON 字段**：MyBatis-Plus 默认把 JSON 字段映射成 `String`，entity 必须显式加 `@TableField(typeHandler = JacksonTypeHandler.class)` + `autoResultMap = true`（Goods 已示范）
3. **WebSocket 握手鉴权**：要么在 `WebSocketHandshakeInterceptor` 校验，要么让 `JwtFilter` 放行 `/ws/**`，不要两边各校验一次
4. **JWT Secret** ≥ 32 字节（HS256）
5. **Redis 序列化**：统一 `Jackson2JsonRedisSerializer`，否则 Key/Value 乱码
6. **时间字段**：Java 端 `LocalDateTime`；Jackson 加 `jackson-datatype-jsr310`；MyBatis-Plus 3.5+ 自动支持
7. **MySQL JSON 列**：可直接 `JSON_OBJECT()` 插入；查询建议 `JSON_CONTAINS` 或在应用层查出来再过滤
8. **文件上传路径**：本地用 `./upload/`，Nginx 静态托管；切勿用临时目录

### 13.3 关键工具类签名（目标态）

```java
// JwtUtil
String createAccess(Long uid, String role);
String createRefresh(Long uid, String role);
Claims parse(String token);
boolean isExpired(String token);

// PasswordUtil
String hash(String raw);
boolean matches(String raw, String hash);

// WebSocketSessionManager
void register(Long uid, WebSocketSession s);
void unregister(WebSocketSession s);
void sendTo(Long uid, Object payload);
Set<Long> onlineUserIds();

// ResultCode 枚举
LOGIN_FAIL(40101), USER_DISABLED(40102), UNAUTHORIZED(40103), …
```

---

> 文档结束。代码改了，本文档要同步改。后续实现推进以本文档为准。
