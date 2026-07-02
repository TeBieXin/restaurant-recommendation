# 餐厅推荐与点餐系统 — 项目说明

本文档基于当前仓库代码整理，描述**整体架构、技术栈、模块职责、接口与数据模型**，便于快速理解与二次开发。

---

## 1. 项目简介

本仓库是一个**前后端分离**的餐厅业务系统，包含：

- **用户端**：登录注册、分类/菜品浏览、购物车、下单与订单流转、**个性化菜品推荐**、钱包充值与余额查看、我的反馈。
- **管理端**：分类与菜品维护、订单管理与统计看板、用户管理、反馈管理、系统设置。

推荐能力由后端 `RecommendationService` 实现：在用户有历史订单时采用**基于用户的协同过滤**（余弦相似度找相似用户，再汇总其偏好菜品）；无历史订单时回退为**按销量排序的热门菜品**。同时结合菜品的 `tasteTags`（口味标签）对推荐分数做加权，并生成简短推荐理由。

**界面与统计（近期）**：用户端与管理端采用统一设计令牌（`restaurant-frontend/src/styles/theme.css`）与 Element Plus 主色对齐；管理端 **数据统计** 页使用 **ECharts** 展示近 7 日订单趋势、订单状态分布、热门菜品 TOP10 柱状图，数据由 `GET /api/admin/order/chart-data` 提供。仪表盘 SQL 已按 MySQL `ONLY_FULL_GROUP_BY` 模式编写子查询，避免分组报错。

---

## 2. 整体架构

```mermaid
flowchart LR
  subgraph client [前端 restaurant-frontend]
    Vue[Vue 3 + Vite]
    EP[Element Plus]
    Pinia[Pinia]
    Router[Vue Router]
  end
  subgraph server [后端 restaurant-recommendation]
    Boot[Spring Boot 3.1]
    Sec[Spring Security + JWT]
    MP[MyBatis-Plus]
    Rec[RecommendationService]
  end
  DB[(MySQL restaurant_db)]
  Vue --> Router
  Vue --> Pinia
  Vue -->|HTTP /api 代理| Boot
  Boot --> Sec
  Boot --> MP
  MP --> DB
  Rec --> MP
```

- 开发环境下，前端 `Vite` 将 `/api` **代理**到 `http://localhost:8080`，与后端同域路径调用。
- 后端默认监听 **8080**，统一响应封装为 `Result<T>`（`code` / `message` / `data`）。

---

## 3. 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、**ECharts**、Axios、Day.js |
| 后端 | Java 17、Spring Boot 3.1.5、Spring Security、Spring Validation |
| 持久层 | MyBatis-Plus 3.5.5、MySQL（`mysql-connector-j`） |
| 安全 | JWT（jjwt 0.11.5）、BCrypt 密码编码 |
| 工具 | Lombok、Hutool |

可选 **Redis** 在 `pom.xml` 与 `application.yml` 中已预留注释，当前未启用。

---

## 4. 仓库目录结构（概要）

```
Project/
├── restaurant-recommendation/     # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/restaurant/
│       ├── RestaurantApplication.java
│       ├── config/                # Security、JWT 过滤器、CORS、MyBatis-Plus
│       ├── controller/            # REST 控制器（auth / user / admin / dish / category）
│       ├── service/               # 业务与推荐逻辑
│       ├── mapper/                # MyBatis Mapper 接口
│       ├── entity/                # 与表对应的实体
│       ├── dto/                   # 请求体、分页、统计、推荐结果、AdminOrderChartData 等
│       └── utils/                 # JwtUtil、UserContext（请求内当前用户）
│   └── src/main/resources/
│       ├── application.yml        # 端口、数据源、JWT、MyBatis-Plus
│       └── mapper/                # 部分自定义 SQL（如 OrdersMapper.xml、DishMapper.xml）
│
└── restaurant-frontend/         # Vue 3 前端
    ├── vite.config.js             # 开发代理 /api -> 8080
    ├── package.json
    └── src/
        ├── api/                   # 按模块划分的接口封装
        ├── layouts/               # UserLayout、AdminLayout
        ├── styles/theme.css       # 全局设计令牌与 Element 主题变量
        ├── views/                 # 登录注册、用户页、管理页（含 Dashboard 图表）
        ├── router/index.js        # 路由与登录守卫（localStorage token）
        └── stores/user.js         # 登录态、按角色跳转
```

---

## 5. 前端功能与路由

| 路径 | 说明 |
|------|------|
| `/login`、`/register` | 登录、注册（无需 token） |
| `/user/home` | 用户首页（菜品浏览等） |
| `/user/cart` | 购物车 |
| `/user/order` | 我的订单 |
| `/user/recommend` | 推荐列表 |
| `/user/feedback` | 我的反馈（提交与历史记录） |
| `/user/wallet` | 我的钱包（余额查看、充值） |
| `/admin/dashboard` | 管理统计看板 |
| `/admin/category` | 分类管理 |
| `/admin/dish` | 菜品管理 |
| `/admin/order` | 订单管理 |
| `/admin/user` | 用户管理（启用/禁用、重置密码） |
| `/admin/feedback` | 反馈管理（处理与回复） |
| `/admin/system` | 系统设置（键值配置） |

路由守卫：除登录/注册外，**无 `localStorage.token` 则跳转登录**。登录成功后根据 `user.role` 为 `ADMIN` 进管理端，否则进用户端。

Axios：`baseURL` 为 `/api`，请求头携带 `Authorization: Bearer <token>`；业务成功以 `code === 200` 为准。

---

## 6. 后端安全与权限

`SecurityConfig` 要点：

- 无 Session，**JWT 无状态**。
- `POST/GET` 等：`/api/auth/**` **匿名可访问**。
- `/api/admin/**` 需要角色 **ADMIN**（`ROLE_ADMIN`）。
- `/api/user/**` 需要 **USER 或 ADMIN**。
- 其余请求默认 **需认证**（例如 `/api/dish/**`、`/api/category/**` 需登录后访问）。

`JwtAuthenticationFilter` 解析 `Authorization: Bearer ...`，校验通过后把 `User` 写入 `UserContext` 与 `SecurityContext`，权限前缀为 `ROLE_` + 令牌中的角色。

**配置项**（`application.yml`）：`jwt.secret`、`jwt.expiration`（默认 86400000 ms，约 24 小时）。生产环境务必更换密钥与数据库密码。

---

## 7. 主要 REST 接口一览

以下为控制器路径摘要；具体参数见各 `Controller` 与 DTO。

### 7.1 认证 `/api/auth`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 登录，返回 `token` 与 `user` |
| POST | `/api/auth/register` | 注册 |

### 7.2 用户信息与用户域 `/api/user`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/user/info` | 当前用户信息（密码已屏蔽） |
| GET | `/api/user/wallet` | 当前用户钱包信息（余额） |
| POST | `/api/user/wallet/recharge` | 钱包充值 |
| GET/POST | `/api/user/feedback/*` | 我的反馈分页、提交反馈 |
| GET/POST/PUT/DELETE | `/api/user/cart/*` | 购物车列表、添加、改数量、删项、清空 |
| GET/POST/PUT | `/api/user/order/*` | 订单分页、详情、创建、取消、支付、确认收货 |

### 7.3 公共业务（需登录）`/api/category`、`/api/dish`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/category/list` | 分类列表 |
| GET | `/api/dish/page` | 菜品分页（关键词、分类） |
| GET | `/api/dish/{id}` | 菜品详情（会记录浏览） |
| GET | `/api/dish/recommend` | 当前用户推荐列表（最多 10 条） |

### 7.4 管理端 `/api/admin`

| 前缀 | 能力 |
|------|------|
| `/api/admin/category` | 分类 CRUD |
| `/api/admin/dish` | 菜品分页、增删改、上下架、销量统计 |
| `/api/admin/order` | 全站订单分页、详情、改状态、订单统计、`GET /api/admin/order/chart-data`（状态分布 + 近 7 日有效订单趋势，供仪表盘图表） |
| `/api/admin/user` | 用户分页、启用/禁用、重置密码 |
| `/api/admin/feedback` | 反馈分页、状态处理、管理员回复 |
| `/api/admin/system-setting` | 系统设置列表与保存 |

---

## 8. 数据模型（实体与表）

实体与 MyBatis-Plus `@TableName` 对应关系如下（实际建表需在 MySQL 中维护，库名默认 `restaurant_db`）。

| 实体 | 表名 | 核心字段说明 |
|------|------|----------------|
| `User` | `user` | 用户名、密码、资料、`role`（ADMIN/USER）、`status`、`balance`（钱包余额） |
| `Category` | `category` | 分类信息 |
| `Dish` | `dish` | 分类、名称、价格、库存、销量、状态、`tasteTags`（逗号分隔口味标签） |
| `Cart` | `cart` | 用户购物车项 |
| `Orders` | `orders` | 订单号、用户、金额、`status`（PENDING/PAID/DELIVERING/COMPLETED/CANCELLED）等 |
| `OrderDetail` | `order_detail` | 订单明细 |
| `UserBrowse` | `user_browse` | 用户浏览记录（详情接口会写入） |
| `Feedback` | `feedback` | 用户反馈内容、评分、处理状态、管理员回复 |
| `SystemSetting` | `system_setting` | 系统配置键值、说明、启用状态 |

订单状态中参与推荐统计的包括：`PAID`、`DELIVERING`、`COMPLETED`。

---

## 9. 推荐算法逻辑（简述）

1. **用户偏好向量**：从上述有效状态订单中汇总每道菜的购买数量。
2. **冷启动**：若无偏好，返回**在售且按销量降序**的菜品作为「热门推荐」。
3. **相似用户**：对其余有订单用户计算与当前用户的**余弦相似度**，取相似度 &gt; 0 且排名前 **5** 的用户。
4. **候选集**：相似用户买过、当前用户未买过的菜品，按出现频次累加为推荐分。
5. **口味加权**：根据用户历史菜品的 `tasteTags` 统计口味权重，对候选菜分数增加加成（实现中为标签命中 × 0.15 的累加）。
6. **输出**：按分数排序，过滤下架（`status != 1`），封装 `DishRecommendation`（菜品、分数、理由文案）。

---

## 10. 给他人安装的完整步骤（从零到可访问）

以下步骤面向**首次在本机部署**的同事或使用者；假设已具备 JDK、Maven、Node、MySQL 的安装权限。

### 10.1 环境要求

| 软件 | 版本建议 | 说明 |
|------|----------|------|
| JDK | **17（必须是 JDK 不是 JRE）** | 与 `pom.xml` / Spring Boot 3.1 一致 |
| Maven | 3.8+ | 编译与运行后端 |
| Node.js | **20.19+** 或 **≥22.12** | 与 `restaurant-frontend/package.json` 的 `engines` 一致 |
| npm | 随 Node 安装 | 执行 `npm install` |
| MySQL | 8.0（推荐）或 5.7+ | 库名示例 `restaurant_db`；`sql_mode` 含 `ONLY_FULL_GROUP_BY` 时本项目仪表盘 SQL 已兼容 |

### 10.2 第一步：获取项目

将本仓库文件夹拷贝到对方电脑（或 `git clone`），下文以项目根目录 `Project/` 为例，其中包含：

- `restaurant-recommendation/`（后端）
- `restaurant-frontend/`（前端）

### 10.3 第二步：准备 MySQL 数据库

1. 启动 MySQL，使用 root 或具备建库权限的账号登录。
2. 创建数据库（字符集建议 utf8mb4）：

```sql
CREATE DATABASE restaurant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **建表与初始数据**：后端启动时会自动初始化 `feedback`、`system_setting` 表，并自动补充 `user.balance` 字段（若不存在）。其余核心表（如 `user`、`category`、`dish`、`cart`、`orders`、`order_detail`、`user_browse`）请提前准备。  
4. 需至少准备：**分类、菜品**等基础数据，否则前端首页为空。测试用户可：  
   - 在前端 **注册** 普通用户；或  
   - 在库中插入用户（密码须为 **BCrypt** 编码；登录页展示的测试账号如 `admin` / `admin123` 仅当库中已存在对应用户时可用）。

### 10.4 第三步：配置并启动后端

1. 用文本编辑器或 IDE 打开：  
   `restaurant-recommendation/src/main/resources/application.yml`
2. 修改数据源为你的本机 MySQL：

   - `spring.datasource.url`：确认主机、端口、库名为 `restaurant_db`（若不同请一并修改）。
   - `spring.datasource.username`、`password`：改为你的 MySQL 账号密码。

3. **安全**：部署到公网或共享环境前，务必修改 `jwt.secret` 为足够长的随机字符串。

4. 在项目根下启动后端（二选一）：

```bash
cd restaurant-recommendation
mvn spring-boot:run
```

若本机未全局安装 Maven，可使用项目内置 wrapper：

```bash
cd restaurant-recommendation
./mvnw spring-boot:run
# Windows: mvnw.cmd spring-boot:run
```

或在 **IntelliJ IDEA** 中打开 `restaurant-recommendation` 目录，运行主类 `com.restaurant.RestaurantApplication`。

5. 控制台出现 `Tomcat started on port(s): 8080` 且无报错，即后端就绪。接口根地址：`http://localhost:8080`。

### 10.5 第四步：安装依赖并启动前端

```bash
cd restaurant-frontend
npm install
npm run dev
```

- 开发服务器默认：**http://localhost:3000**  
- 浏览器访问上述地址；前端会将 **`/api` 请求代理到 http://localhost:8080**（见 `vite.config.js`），无需单独配置 CORS 即可联调。

### 10.6 第五步：验证功能

1. 打开 `http://localhost:3000`，进入 **登录**。  
2. 使用库中已有管理员账号登录后，应能进入 **管理后台 → 数据统计**，查看统计卡片与 **ECharts** 图表（依赖订单数据；无近 7 日订单时趋势图可为零）。  
3. 使用普通用户可访问点餐、购物车、订单、推荐、我的反馈、我的钱包页面；钱包充值后可看到余额变化，订单支付会按金额扣减余额。

### 10.7 端口被占用时

- 后端端口在 `application.yml` 的 `server.port`（默认 **8080**）。  
- 前端端口在 `vite.config.js` 的 `server.port`（默认 **3000**）。  
- 若修改后端端口，必须同步修改 `restaurant-frontend/vite.config.js` 中 `proxy['/api'].target` 的端口号。

### 10.8 生产环境构建前端（可选）

```bash
cd restaurant-frontend
npm run build
```

生成 `dist/` 目录，可部署到 Nginx 等；需将 **`/api` 反向代理**到真实后端服务地址（与开发环境的 Vite 代理作用相同）。

### 10.9 联调说明

- 接口统一返回 `Result<T>`（`code` / `message` / `data`）；前端以 **`code === 200`** 为成功。  
- 后端已配置 CORS；开发模式下主要依赖 Vite 代理，一般不会出现浏览器跨域拦截。

---

## 11. 扩展与维护建议

- **生产安全**：更换 JWT 密钥、强密码策略、HTTPS、限制管理端访问来源。
- **性能**：用户量增大时，相似用户全表扫描可改为采样、离线预计算或引入缓存（已注释的 Redis 可作为方向）。
- **测试**：`src/test` 下仅有默认应用上下文测试，可按模块补充接口与推荐逻辑单测。

---

## 12. 文档与代码同步说明

- 新增管理端图表相关 DTO：`AdminOrderChartData`、`OrderStatusStat`、`DailyOrderPoint`；Mapper 方法见 `OrdersMapper.xml` 中 `selectOrderCountGroupByStatus`、`selectDailyOrderCountsLast7Days`。  
- 若后续变更接口路径、端口或依赖版本，请同步更新本文档 **第 5、7、10 节**。

---

*文档随仓库代码维护；接口与配置以实际源码为准。*
