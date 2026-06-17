# 🎫 微服务票务平台 (Ticket Service System)

基于 Spring Cloud 微服务架构的在线票务平台，支持用户注册登录、浏览演出、选座购票、订单管理等完整业务流程，重点解决高并发场景下的购票问题。

---

## 📌 项目亮点

- **高并发购票方案**：Redis Lua 原子扣库存 → Kafka 异步下单 → 本地消息表保证一致性 → 定时对账兜底，四层防护杜绝超卖
- **完整的微服务治理**：Nacos 注册/配置中心 + Sentinel 熔断限流 + Spring Cloud Gateway 网关鉴权
- **分布式锁与幂等设计**：Redisson 分布式锁 + Redis 幂等 Token，防止重复购票
- **前后端分离**：Vue 3 + Element Plus 前端，Spring Boot 后端，RESTful API 设计
- **统一架构封装**：全局异常处理、统一响应格式、分页封装、用户上下文透传等公共能力抽离

---

## 🛠 技术栈

### 后端

| 技术 | 说明 |
|------|------|
| Spring Boot 2.7 | Web 服务框架 |
| Spring Cloud 2021 | 微服务框架 |
| Spring Cloud Alibaba | Nacos / Sentinel 组件 |
| Spring Cloud Gateway | API 网关（鉴权/路由/限流/跨域） |
| MyBatis-Plus | ORM 框架 + 分页插件 |
| MySQL 8.0 | 关系型数据库 |
| Redis + Redisson | 分布式缓存 + 分布式锁 |
| Kafka | 消息队列（异步下单） |
| JWT (jjwt) | 用户认证 |
| Knife4j (Swagger) | API 文档 |
| OpenFeign | 服务间调用 |
| HikariCP | 数据库连接池 |
| Hutool | Java 工具类库 |
| Lombok | 代码简化 |

### 前端

| 技术 | 说明 |
|------|------|
| Vue 3 | 前端框架 (Composition API) |
| Vue Router | 路由管理 |
| Pinia | 状态管理 |
| Element Plus | UI 组件库 |
| Axios | HTTP 请求封装 |
| dayjs | 日期处理 |

---

## 📂 项目结构

```
ticket-service-system/
├── ticket-common/                      # 公共模块
│   ├── ticket-common-core              #   统一响应/异常/分页/用户上下文
│   ├── ticket-common-mybatis           #   MyBatis-Plus 封装（BaseMapper/BaseService）
│   ├── ticket-common-redis             #   Redis 工具类 + Redisson 分布式锁
│   ├── ticket-common-kafka             #   Kafka 消息发送封装
│   ├── ticket-common-swagger           #   Knife4j API 文档配置
│   └── ticket-common-feign             #   Feign 拦截器（用户信息透传）
│
├── ticket-gateway          (8080)      # API 网关
│   ├── JWT 鉴权过滤器
│   ├── 跨域配置
│   ├── 路由转发
│   └── 全局异常处理
│
├── ticket-auth             (8081)      # 认证服务
│   ├── 用户登录/注册
│   ├── JWT Token 生成/刷新/校验
│   └── 退出登录
│
├── ticket-user             (8082)      # 用户服务
│   ├── 用户信息查询
│   └── 个人信息修改
│
├── ticket-content          (8083)      # 内容服务
│   ├── 首页数据（热门演出+分类）
│   ├── 分类列表
│   ├── 节目详情（场次+票等级）
│   └── Redis 缓存热门数据
│
├── ticket-order            (8084)      # 订单服务
│   ├── 创建订单
│   ├── 订单详情/列表查询
│   ├── 取消订单
│   └── 订单超时处理
│
├── ticket-purchase         (8085)      # 购票服务 ⭐高并发核心
│   ├── Redis Lua 原子扣库存
│   ├── 分布式锁防超卖
│   ├── 幂等性校验
│   ├── Kafka 异步下单
│   ├── 本地消息表（数据一致性保障）
│   ├── 补偿重试任务（指数退避）
│   └── 库存对账任务（Redis vs DB 兜底校准）
│
├── ticket-frontend         (3000)      # Vue 3 前端
│   ├── 登录/注册页
│   ├── 首页（热门推荐+分类导航）
│   ├── 分类节目列表
│   ├── 节目详情（场次选择+票等级）
│   ├── 购票页面
│   ├── 订单列表/详情
│   └── 个人中心
│
└── doc/sql/                            # 数据库脚本
    ├── ticket_auth.sql                 #   用户库（1张表）
    ├── ticket_content.sql              #   内容库（4张表）
    ├── ticket_order.sql                #   订单库（3张表）
    └── ticket_purchase.sql             #   购票库（2张表）
```

---

## 🚀 高并发购票架构

```
用户请求
    │
    ▼
[第一层：流量削峰]
    Sentinel 限流 + 幂等 Token 校验
    │
    ▼
[第二层：Redis Lua 原子扣库存]
    Lua 脚本保证原子性，不直接操作 DB
    扣减成功 → 写本地消息表 → 发送 Kafka
    扣减失败 → 直接返回售罄
    │
    ▼
[第三层：Kafka 异步下单]
    Consumer 消费消息 → 创建订单 → 落库
    │
    ▼
[第四层：补偿与对账]
    补偿任务(30s)：扫描本地消息表，重发失败消息（指数退避）
    对账任务(5min)：对比 Redis 库存与 DB 库存，自动修复差异
```

---

## 🗄 数据库设计

共 **4 个数据库，11 张表**：

| 数据库 | 表 | 说明 |
|--------|-----|------|
| ticket_auth | ticket_user | 用户表 |
| ticket_content | ticket_category | 分类表 |
| | ticket_show | 节目/演出表 |
| | ticket_show_session | 场次表 |
| | ticket_level | 票等级表 |
| ticket_order | ticket_order | 订单主表 |
| | ticket_order_detail | 订单详情表 |
| | ticket_pay_order | 支付单表 |
| ticket_purchase | ticket_stock | 库存表 |
| | purchase_message | 本地消息表（一致性保障） |

---

## 🔧 环境要求

| 软件 | 版本 |
|------|------|
| JDK | 1.8+ |
| Maven | 3.6+ |
| MySQL | 8.0 |
| Redis | 5.0+ |
| Nacos | 2.x |
| Kafka | 3.x |
| Node.js | 16+ |

---

## 📦 快速启动

### 1. 初始化数据库

```bash
# 依次执行 doc/sql 下的建表脚本
mysql -u root -p < doc/sql/ticket_auth.sql
mysql -u root -p < doc/sql/ticket_content.sql
mysql -u root -p < doc/sql/ticket_order.sql
mysql -u root -p < doc/sql/ticket_purchase.sql
```

### 2. 启动中间件

```bash
# 启动 Redis
redis-server

# 启动 Nacos（单机模式）
cd nacos/bin && startup.cmd -m standalone

# 启动 Kafka（根据实际安装方式）
```

### 3. 编译后端

```bash
cd ticket-service-system
mvn clean install -DskipTests
```

### 4. 启动服务

按以下顺序启动（IDEA 中运行各 Application 主类）：

```
Gateway  (8080) → Auth (8081) → User (8082) → Content (8083) → Order (8084) → Purchase (8085)
```

### 5. 启动前端

```bash
cd ticket-frontend
npm install
npm run dev
```

### 6. 访问

- 前端页面：http://localhost:3000
- API 网关：http://localhost:8080
- API 文档：http://localhost:8081/doc.html
- Nacos 控制台：http://localhost:8848/nacos

**测试账号**：`testuser / 123456` 或 `admin / 123456`

---

## 📡 API 接口概览

### 认证服务 `/api/auth`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/refresh | 刷新 Token |
| POST | /api/auth/logout | 退出登录 |

### 内容服务 `/api/content`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/content/home | 首页数据 |
| GET | /api/content/category/list | 分类列表 |
| GET | /api/content/category/{id}/shows | 分类下的节目 |
| GET | /api/content/show/{id} | 节目详情 |
| GET | /api/content/show/hot | 热门节目 |

### 订单服务 `/api/order`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/order/create | 创建订单 |
| GET | /api/order/{orderNo} | 订单详情 |
| GET | /api/order/list | 订单列表 |
| POST | /api/order/{orderNo}/cancel | 取消订单 |

### 购票服务 `/api/purchase`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/purchase/buy | 购票（高并发入口） |

---

## 📋 统一响应格式

```json
{
  "code": 10000,
  "message": "操作成功",
  "data": {},
  "timestamp": 1717000000000
}
```

错误码规范：
- `10000` 成功
- `10xxx` 通用错误
- `20xxx` 用户服务
- `30xxx` 内容服务
- `40xxx` 订单服务
- `50xxx` 购票服务
- `60xxx` 支付服务

---

## 📝 License

本项目仅供学习交流使用。
