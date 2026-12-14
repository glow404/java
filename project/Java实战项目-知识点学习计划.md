# 基于知识点的 Java 实战项目学习计划

> 工作区：`C:/Users/Administrator/Desktop/java/project`
> 编排原则：**知识点是主线，项目只是知识点的载体**。同一个知识点在 4 个项目里出现多次时，按「最简单实现 → 生产级实现」的顺序纵向对照学，而不是把项目一个一个从头刷完。
> 时间基准：按每周 10–15 小时估算，约 20–24 周。已有基础可直接跳到对应阶段（见第 1 节自测）。

---

## 1. 先定位自己的起点

| 自测题 | 答不上来 → 从这阶段开始 |
| --- | --- |
| 能说清 `@RestController` → `Service` → `Mapper` 一次请求怎么走？`pom.xml` 的 parent/dependencyManagement 分别干什么？ | 阶段 0 |
| 能独立写出分页查询 + 新增 + 修改 + 删除，并设计 DTO / VO？ | 阶段 1 |
| 能解释 JWT 为什么能替代 Session、拦截器与过滤器的区别、Redis 缓存穿透怎么防？ | 阶段 2 |
| 能说清注册中心、网关、Feign、配置中心各自解决什么问题？ | 阶段 3 |
| 能讲出分布式锁、幂等、事务提交后发消息、限流算法各自的坑？ | 阶段 4 |
| 能自己抽一个 Spring Boot Starter、用策略模式替换掉一堆 if-else？ | 阶段 5（直接做复盘与输出） |

---

## 2. 项目盘点：每个项目在计划里的角色

| 项目 | 本地实际内容 | 技术栈 | 在计划中的角色 |
| --- | --- | --- | --- |
| `tlias-web-management` | 完整可运行的小单体，约 30 个 Java 类；`target/classes` 有编译产物 | Spring Boot 2.7.5、MyBatis、PageHelper、JWT、AOP、Filter/Interceptor、阿里云 OSS、全局异常、**Java 11** | **最佳起点**：代码量最小、知识点密度最高，一两天能通读全部源码 |
| `外卖`（苍穹外卖） | **只有讲义**（day01–day12，缺 day04/day09 实战）、Vue3 管理端源码 + 3 份前端讲义、uni-app 小程序源码（含一个 develop-wsy 分支版）；**没有后端 Java 源码** | Spring Boot、MyBatis、Nginx、Swagger、Redis/Spring Cache、HttpClient、微信登录、Spring Task、WebSocket、POI、ECharts；前端 Vue3+TS；小程序 uni-app | **阶段 1–2 主线**：按讲义自己把后端写出来，是唯一的「从零手写」训练场 |
| `heima-leadnews1` / `heima-leadnews2` | 两份同一项目的**不同阶段快照**，各 8 个聚合模块；含 `heima-leadnews-test` 下 7–8 个技术 demo | Spring Cloud Alibaba（Nacos / Gateway / Feign+Hystrix）、Kafka(+Streams)、ES、MongoDB、MinIO、Redis、XXL-JOB、Seata、DFA、Tess4j OCR、阿里云内容安全 | **阶段 3 主战场**：微服务与中间件；1→2 的差异本身就是一堂「代码演进」课 |
| `MallChat` + `MallChatWeb` | 后端 424 个 Java 文件（1 业务服务 + 5 个 starter），前端 Vue3 工程，`docs/mallchat.sql` 约 21 张表 | Netty/WebSocket、RocketMQ、Redisson、Caffeine、MyBatis-Plus、JWT、MinIO、DFA/AC 自动机、自定义 starter；前端 Vue3+TS+Pinia+Vite+Alova | **阶段 4–5 主战场**：高并发、设计模式、造轮子、工程化 |
| `天机学堂` | **仅 2 个文本文件**：飞书在线笔记地址、蓝湖原型地址、`git.tianji.com` Gogs 仓库入口（tjxt/123321），无本地源码 | 在线微服务课程项目 | 备选/补充，不纳入主线；需要时按笔记链接取资料 |

**两个 leadnews 版本的关键差异（务必对照看）**：`1` 保留 `heima-leadnews-seata` 且 `WmNewsAutoScanServiceImpl` 带 `@GlobalTransactional`；`2` 把 Seata 注释停用，新增 `comment` 服务（MongoDB）、`xxljob-demo`、`@XxlJob` 真实任务、Kafka Streams 热点文章计算（`HotArticleStreamHandler` / `ComputeHotArticleJob`）、自媒体评论管理与统计，并把中间件配置从 Nacos 下沉到本地 `bootstrap.yml`。两版父 POM 完全相同，**Sentinel / Zipkin / Sleuth 均未落地**，不要浪费时间找。

---

## 3. 知识点全景（L0 → L5）

| 层 | 知识点 | 先修 | 首个落点（最简实现） | 进阶落点（生产级实现） |
| --- | --- | --- | --- | --- |
| **L0 地基** | Java SE、集合/异常/泛型/反射、JDBC、SQL 与多表联查、Maven、Git、HTTP/RESTful、前后端分离、Linux 基本操作 | — | `tlias-web-management/pom.xml` | 全部项目（项目里没有专门教程，需自行补齐） |
| **L1 单体 Web** | Spring Boot 自动配置、IOC/DI、Spring MVC、三层架构、统一响应 `Result`、全局异常、参数校验、DTO/VO/POJO、分页、Lombok、Swagger/Knife4j、MyBatis / MyBatis-Plus | L0 | `tlias/.../controller/DeptController.java`、`pojo/Result.java`、`exception/GlobalExceptionHandler.java` | `外卖/讲义/day01`、`day02`；`MallChat/.../domain/vo/response/ApiResult.java` |
| **L2 单体工程化** | Filter / Interceptor / JWT 认证、AOP（日志、公共字段自动填充、自定义注解）、`@ConfigurationProperties`、事务、文件上传（OSS/MinIO）、ThreadLocal 上下文、连接池与配置管理 | L1 | `tlias/.../interceptor/LoginCheckInterceptor.java`、`filter/LoginCheckFilter.java`、`aop/LogAspect.java`、`utils/JwtUtils.java`、`utils/AliOSSUtils.java` | `外卖/讲义/day03`（公共字段自动填充）、`day06`（微信登录）；`MallChat/.../intecepter/TokenInterceptor.java` |
| **L3 中间件与业务能力** | Redis 五大数据结构、Spring Data Redis、Spring Cache 与缓存一致性、定时任务 cron / Spring Task / XXL-JOB、WebSocket（原生 / Netty）、HttpClient 与第三方 API、消息队列、ES 搜索、MongoDB、Excel(POI)、ECharts 报表 | L2 | `外卖/讲义/day05`（Redis 入门）、`day07`（缓存菜品/Spring Cache）、`day10`（Spring Task + WebSocket）、`day11`（ECharts）、`day12`（POI） | `leadnews-test/*-demo`、`MallChat/.../common/websocket/NettyWebSocketServer.java` |
| **L4 微服务与分布式** | Nacos 注册/配置中心、Gateway 全局过滤与鉴权、OpenFeign 与降级、多模块聚合、分布式 ID（雪花）、分布式锁 Redisson、分布式事务 Seata、延迟任务与可靠消息（本地消息表）、限流四算法、Kafka / RocketMQ、Kafka Streams、多级缓存、线程池隔离、事件驱动与 `@TransactionalEventListener` | L3 | `leadnews*/heima-leadnews-test/`（先用 demo 单点突破）、`leadnews-app-gateway/.../AuthorizeFilter.java`、`feign-api/.../IArticleClient.java` | `MallChat/mallchat-tools/`（限流 starter、secure-invoke）、`HotArticleStreamHandler.java` |
| **L5 架构与设计** | 策略+工厂、模板方法、适配器/建造者/责任链、领域建模与分包、自定义 starter 与 `spring.factories` 自动装配、消息类型体系、批量缓存框架抽象、游标分页、幂等设计、多节点 WS 广播推送、可观测性（traceId/MDC）、接口压测、SQL 版本管理 | L4 | `MallChat/.../service/strategy/msg/MsgHandlerFactory.java` + `AbstractMsgHandler.java` | `MallChat/.../service/cache/AbstractRedisStringCache.java`、`PushService`+`PushConsumer`、`docs/version/*.sql`、`src/test/.../websocket/Simulator.java` |

---

## 4. 六条纵向主线（这份计划的核心）

**不要按项目顺序学，按这 6 条线逐个知识点纵向打通。** 每条线都是「看最简实现 → 看业务版 → 看生产版 → 自己重写一遍」。

### 主线 A：认证与权限
1. `tlias/.../utils/JwtUtils.java` + `interceptor/LoginCheckInterceptor.java` + `filter/LoginCheckFilter.java` —— 同一件事的两种实现，对比 `Filter` 与 `HandlerInterceptor` 的执行时机。
2. `外卖/讲义/day01`（完善登录）+ `day02`（ThreadLocal 存当前用户）→ `day03` 公共字段自动填充。
3. `leadnews2/heima-leadnews-gateway/heima-leadnews-app-gateway/.../filter/AuthorizeFilter.java` + `utils/AppJwtUtil.java` —— 鉴权上移到网关，`userId` 注入 header 向下游传。
4. `MallChat/.../intecepter/TokenInterceptor.java` + `LoginServiceImpl.java`（token 存 Redis、自动续期、白名单）+ `WebSocketServiceImpl.scanSuccess()`（微信扫码登录）。
5. `MallChat/docs/mallchat.sql` 的 `role` / `user_role` / `black` 表 —— 补上 RBAC 与黑名单。

**验收**：能画出「单体 Session → 单体 JWT → 网关统一鉴权 → 中心化 token + 扫码登录」的演进图，并说清每一步解决了什么问题、引入了什么新问题。

### 主线 B：缓存
1. `外卖/讲义/day05`：五种数据类型 + 常用命令 + Spring Data Redis；`day07`：手写缓存菜品、Spring Cache 注解缓存套餐、清理策略。
2. `leadnews2/.../common/redis/CacheService.java`：`opsForList`/`opsForZSet`/`pipeline`/`tryLock` 的封装；`schedule/.../TaskServiceImpl.java` 看 Redis 不当缓存而当**延迟队列**用。
3. `MallChat/.../service/cache/AbstractLocalCache.java`（Caffeine `refreshAfterWrite`）+ `AbstractRedisStringCache.java`/`BatchCache.java`（`mget` 批量取 → 差集回源 → `mset` 回填）。

**验收**：能独立说清缓存穿透/击穿/雪崩各自的解法，以及「本地缓存 + 分布式缓存」两级架构下脏数据怎么收敛。

### 主线 C：异步、定时与消息
1. `外卖/讲义/day10` Spring Task + cron；`leadnews-test/task-demo`（`@Scheduled`）。
2. `leadnews2/.../schedule/.../TaskServiceImpl.java` DB+Redis list/zset 的延迟任务；对照 `utils/common/DelayedTask.java`（JDK `DelayQueue` 单机版）。
3. `leadnews-test/xxljob-demo` → `article/.../job/ComputeHotArticleJob.java`（`@XxlJob` 真实任务）。
4. `leadnews-test/kafka-demo` → `behavior/.../ApLikesBehaviorServiceImpl.java` 发消息 → `article/.../stream/HotArticleStreamHandler.java` Kafka Streams 窗口聚合。
5. `MallChat/mallchat-tools/mallchat-transaction/`：`@SecureInvoke` + `secure_invoke_record` 本地消息表，保证**事务提交后**消息必发、失败指数退避重试；`PushService` + `PushConsumer`（RocketMQ `BROADCASTING`）解决多节点 WS 推送。

**验收**：能回答「`@Transactional` 里直接发 MQ 有什么问题」，并给出至少两种可靠消息方案。

### 主线 D：AOP、注解与基础设施
1. `tlias/.../anno/Log.java` + `aop/LogAspect.java` + `config/WebConfig.java`（自定义注解 + 环绕通知 + 拦截器注册）。
2. `外卖/讲义/day03` 用 AOP + 反射做公共字段自动填充。
3. `leadnews2/model/.../annotation/IdEncrypt.java` + `common/jackson/ConfusionSerializer.java`（Jackson 序列化层做 ID 混淆）。
4. `MallChat`：`@RedissonLock`（注意 `RedissonLockAspect` 上 `@Order(0)` 保证锁在事务外）、`@FrequencyControl`（SpEL 拼 key）、`@SecureInvoke`、`WebLogAspect`（StopWatch 耗时）、`HttpTraceIdFilter` + MDC 链路追踪。
5. `MallChat/mallchat-oss-starter/.../META-INF/spring.factories` 与 `leadnews2/heima-leadnews-basic/heima-file-starter/.../spring.factories`：看「业务内轮子 → 抽成 starter」的两种写法。

**验收**：自己写一个 starter，提供「一个注解实现接口幂等」，并在另一个模块里只加依赖就生效。

### 主线 E：文件、搜索与第三方能力
1. `tlias/.../utils/AliOSSUtils.java` + `AliOSSProperties.java`（配置绑定 + 阿里云 OSS）。
2. `leadnews-test/minio-demo` → `heima-file-starter/FileStorageService.java` → `article/.../ArticleFreemarkerServiceImpl.java`（Freemarker 生成静态页上传）。
3. `MallChat/mallchat-tools/mallchat-oss-starter/MinIOTemplate.java`：预签名 URL / PostPolicy **前端直传**，对比「经过后端中转」的带宽差异。
4. `leadnews-test/es-init/.../ApArticleTest.java`（建索引 + MySQL 批量导入）→ `search/.../SyncArticleListener.java`（Kafka 增量同步 ES）→ `mongo-demo`（评论/搜索历史）。
5. `外卖/讲义/day06` HttpClient + 微信登录；`day08` 微信支付；`leadnews` 的 `GreenTextScan`/`GreenImageScan`/`Tess4jClient`（第三方 API 集成范式）。

**验收**：能独立看第三方文档写出可运行 demo（这也是苍穹外卖「能力目标」里明确要求的自学能力）。

### 主线 F：实时通信
1. `外卖/讲义/day10`：原生 WebSocket 做来单提醒 / 客户催单（单实例、简单）。
2. `MallChat/.../websocket/NettyWebSocketServer.java`：Pipeline 顺序 `IdleStateHandler → HttpServerCodec → HttpObjectAggregator → HttpHeadersHandler → WebSocketServerProtocolHandler`；`HttpHeadersHandler` 取 token 与真实 IP；`NettyUtil` 用 `AttributeKey` 透传。
3. `NettyWebSocketServerHandler.java`：握手完成触发认证、`READER_IDLE` 踢下线、上下线发布 `UserOnlineEvent`/`UserOfflineEvent`（`@Async @EventListener`）。
4. `WebSocketServiceImpl.java`：`ConcurrentHashMap` + `CopyOnWriteArrayList` 维护连接索引、`websocketExecutor` 线程池 `writeAndFlush`；`PushService` + MQ 广播解决集群推送。
5. `src/test/.../websocket/Simulator.java`：用 Netty 客户端模拟并发连接做压测。

**验收**：能说清「单机 WS → 集群 WS」为什么必须引入广播，以及心跳、重连、消息幂等怎么处理。

---

## 5. 分阶段执行计划

### 阶段 0｜地基与最小单体（第 1–2 周）
- **知识点**：L0 + L1 最小集（Spring Boot、三层架构、MyBatis、RESTful、统一响应、分页）。
- **动手**：通读 `tlias-web-management/src/main/java` 全部 30 个类（一天够），画一张请求时序图；把 `DeptController` 的 CRUD 关掉源码自己重写一遍；跑通 `application.yml` 连本地 MySQL。
- **验收**：不看源码能说出 `PageHelper` 分页、`Result` 统一封装、`GlobalExceptionHandler` 三者如何协作；能独立新增一张表的 CRUD 接口。

### 阶段 1｜单体 CRUD 闭环（第 3–6 周）
- **知识点**：L1 全集 + L2 前半（DTO/VO 设计、JWT、拦截器、AOP、配置绑定、文件上传）。
- **材料**：`外卖/讲义/day01–day03` + `必读：课程结构和能力目标.txt`；前端 `前端源码/讲义/day01–day03` 配套看 Vue3 如何调后端。
- **动手**：**自己搭后端工程**（本地没有后端源码，这是刻意留的训练）。按 day01 搭 Nginx 反向代理 + Swagger；按 day02 写员工/分类管理；按 day03 写菜品管理并用 AOP 实现公共字段自动填充；day04 无讲义，按 day03 的套路独立实现套餐管理。
- **验收**：完成「需求分析 → 表设计 → 接口设计 → DTO/VO → 编码 → 联调」全流程；day04 实战不靠参考答案独立完成。

### 阶段 2｜中间件与完整业务闭环（第 7–11 周）
- **知识点**：L3 前半（Redis、缓存、HttpClient、微信登录、Spring Task、原生 WebSocket、POI、ECharts）。
- **材料**：`外卖/讲义/day05–day12`；`微信小程序源代码/`（uni-app 端）+ `小程序开发流程.md`；day09 无讲义，独立实现历史订单与订单管理。
- **动手**：把 Redis 缓存菜品/套餐、购物车、下单、来单提醒、图形报表、Excel 导出全部跑通；对照小程序端看前后端字段如何对齐。
- **验收**：能解释「为什么下单要校验库存/购物车一致性」「来单提醒走 WS 而不是轮询」；完成一次完整下单流程的端到端联调。

### 阶段 3｜微服务与中间件（第 12–17 周）
- **知识点**：L4 前半（Nacos、Gateway、Feign、配置中心、多模块、ES/MongoDB/MinIO/Kafka/XXL-JOB）。
- **顺序很重要**：**先跑 `heima-leadnews-test` 的 8 个 demo 单点突破**（每个半天到一天），再进业务服务，否则会被环境压垮。
  1. `task-demo` → `xxljob-demo`（定时任务两代方案）
  2. `minio-demo` → `mongo-demo` → `es-init`（三种存储）
  3. `kafka-demo` → `KafkaStreamQuickStart`（消息与流计算）
  4. `freemarker-demo` → `tess4j-demo`（模板与 OCR）
  5. 再按 `app-gateway → user → wemedia → article → search → behavior → schedule → comment` 的顺序读业务链路
- **动手**：以「一篇文章从自媒体发布 → 自动审核 → 延迟发布 → 同步 ES → APP 端搜索 → 用户点赞 → 热点计算」为主线，把链路上的每个类串起来并画流程图。
- **验收**：能独立启动 3 个以上服务并完成一次跨服务调用；能说清网关鉴权、Feign 降级、延迟任务刷新三个机制。

### 阶段 4｜分布式进阶与高并发（第 18–21 周）
- **知识点**：L4 后半 + L5 前半（分布式锁、幂等、可靠消息、限流四算法、多级缓存、事件驱动、设计模式、Netty）。
- **材料**：`heima-leadnews1`（Seata 部分）→ `heima-leadnews2`（热点计算部分）→ `MallChat`。
- **MallChat 阅读顺序**：`docs/mallchat.sql`（先建领域模型）→ `common/common/`（基建：统一响应、异常、JWT、线程池、事件）→ `common/websocket/`（Netty 全链路）→ `user/`（扫码登录）→ `chat/.../strategy/msg/`（策略工厂）→ `service/cache/`（批量缓存框架）→ `mallchat-tools/`（抽成 starter）。
- **动手**：单跑 `mallchat-frequency-control` 的四种限流算法并压测对比；用 `Simulator` 模拟 1000 连接；把 `@SecureInvoke` 的本地消息表机制移植成自己的小 demo。
- **验收**：能讲清「锁在事务外」的原因、`@TransactionalEventListener` 与 `TransactionSynchronization.afterCommit` 的区别、四种限流算法各自的边界。

### 阶段 5｜复盘、造轮子与输出（第 22–24 周）
- **目标**：把「看过」变成「能讲、能写、能写进简历」。
- **动手**：
  1. 用一张表把 6 条主线在 4 个项目里的实现差异写出来（这就是天然的面试素材）。
  2. 选一个主线做改造：例如把 `tlias` 的 JWT 换成网关统一鉴权、给 `外卖` 加 Redisson 分布式锁防重复下单、把 `MallChat` 的 DFA 换成 AC 自动机并压测对比。
  3. 自己写一个 Spring Boot Starter（幂等 / 限流 / 日志三选一），发布到本地 Maven 仓库并在项目里引用。
  4. 给每个阶段写一份「问题—方案—踩坑」复盘笔记。
- **验收**：能在不看源码的情况下，白板讲出一条完整业务链路的技术选型与取舍。

---

## 6. 周节奏建议

| 周 | 阶段 | 主线 | 每周交付物 |
| --- | --- | --- | --- |
| 1–2 | 0 | — | tlias 全量源码注释 + 请求时序图 |
| 3–6 | 1 | A、D | 苍穹外卖后端 day01–04 自写代码、接口文档 |
| 7–11 | 2 | B、C(前)、E(前)、F(前) | 完整点餐闭环可运行 + 小程序联调 |
| 12–14 | 3 | — | 8 个 leadnews-test demo 全部跑通 + 笔记 |
| 15–17 | 3 | A、C、E | 文章全链路流程图 + 3 服务联调 |
| 18–21 | 4 | B、C、D、F | MallChat 源码笔记 + 限流压测报告 + 1000 连接压测 |
| 22–24 | 5 | 全部 | 6 条主线对照表 + 自研 starter + 复盘文档 |

每周固定节奏建议：**2 天读源码/讲义 → 2 天手写实现 → 1 天联调排错 → 1 天写复盘**。复盘不能省，项目多、知识点散，不写笔记三个月后会全部忘光。

---

## 7. 环境准备与已知坑（动手前先看）

| 坑 | 说明 | 建议 |
| --- | --- | --- |
| **外卖没有后端源码** | 本地只有讲义、Vue3 管理端、uni-app 小程序 | 按讲义自己建工程；这正是阶段 1 的训练目标，别去找「完整版源码」抄 |
| **外卖 day04 / day09 无讲义** | `讲义/必读.txt` 明确说明是项目实战日 | 当作阶段验收：不看答案独立实现套餐管理、历史订单 |
| **JDK 版本不一致** | `tlias` 是 Java 11，leadnews / MallChat 是 Java 8 | 装 JDK 8 + 11/17 多版本，用 IDEA 按模块设置，别全局改 |
| **leadnews 依赖固定内网 IP** | 所有 `bootstrap.yml` 指向 `192.168.200.130`（Nacos/Kafka/Redis/Mongo/MinIO/XXL-JOB/Seata） | 需导入课程虚拟机镜像，或把这些地址逐一改成本地/容器地址；否则服务起不来 |
| **MallChat 需要外部配置** | `README` 要求 `spring.profiles.active=test` 并自备 `application-test.properties`；依赖 MySQL、Redis、MinIO、RocketMQ、微信开放平台 | 先只跑 `mallchat-tools` 里的限流/事务模块做单元测试，环境齐了再启主服务 |
| **Sentinel / Zipkin / Sleuth** | 两个 leadnews 版本均未实际引入 | 不用找，属于课程清单里未落地的内容 |
| **MallChatWeb 前端** | Node ≥ 16.16、pnpm ≥ 8.4，`pnpm i` + `pnpm run dev` | 作为「读懂前后端如何对接」的辅助，不必深挖前端 |
| **天机学堂** | 本地只有链接，代码在 `git.tianji.com` Gogs（tjxt/123321） | 主线之外的补充材料，需要时再取 |

---

## 8. 完成度自检清单

- [ ] 能独立搭建一个 Spring Boot 单体工程并完成 CRUD + 分页 + 统一响应 + 全局异常
- [ ] 能实现 JWT 登录，并说清 Filter / Interceptor / 网关鉴权三种位置的差别
- [ ] 能用 AOP 写至少一个自定义注解（日志 / 字段填充 / 幂等 / 限流）
- [ ] 能写出 Redis 缓存方案，并说清一致性、穿透、击穿、雪崩
- [ ] 能跑通一个跨服务调用（Feign + 降级）和一个 MQ 生产消费链路
- [ ] 能解释延迟任务的 DB + Redis list/zset 方案为什么这样设计
- [ ] 能独立跑通 WebSocket 双向通信，并说清集群下如何广播
- [ ] 能说出至少 3 种限流算法的实现差异，能实现其中 1 种
- [ ] 能讲清「事务里发消息」的问题与本地消息表方案
- [ ] 能识别并用策略+工厂+模板方法重构一段 if-else 业务代码
- [ ] 能自己写一个 Spring Boot Starter 并在其他模块中自动装配生效
- [ ] 6 条主线各写出一份「项目间实现差异」对照笔记
