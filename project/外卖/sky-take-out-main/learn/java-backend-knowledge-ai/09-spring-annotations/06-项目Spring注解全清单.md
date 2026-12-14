# 苍穹外卖项目 Spring 注解全清单（速查表）

> 数据来源：对项目全部 143 个 `.java` 文件做 `@注解` 词频扫描，逐条核对使用位置后整理。
> 表格中的「次数」是该注解在项目中出现的实际次数，可用于判断哪些是核心写法。

## 0. 概览

项目共出现 **32 个 Spring 系注解**，另有 8 类"非 Spring 但常被误认为 Spring"的注解（Lombok / MyBatis / Swagger / Jackson / Jakarta WebSocket / Java 内置）。

| 分类 | 注解数 | 主要注解 |
| --- | --- | --- |
| 启动与容器 | 9 | `@SpringBootApplication`、`@EnableTransactionManagement`、`@EnableCaching`、`@Configuration`、`@Bean`、`@Component`、`@Service`、`@Autowired`、`@ConditionalOnMissingBean` |
| 配置属性 | 2 | `@ConfigurationProperties`、`@Value` |
| Web 请求映射 | 6 | `@RestController`、`@RequestMapping`、`@GetMapping`、`@PostMapping`、`@PutMapping`、`@DeleteMapping` |
| 参数绑定 | 4 | `@RequestBody`、`@PathVariable`、`@RequestParam`、`@DateTimeFormat` |
| 异常处理 | 2 | `@RestControllerAdvice`、`@ExceptionHandler` |
| 事务与缓存 | 5 | `@EnableTransactionManagement`、`@Transactional`、`@EnableCaching`、`@Cacheable`、`@CacheEvict` |
| AOP | 3 | `@Aspect`、`@Pointcut`、`@Before` |
| 定时任务 | 1 | `@Scheduled` |

---

## 1. 启动与容器类

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@SpringBootApplication` | 1 | 组合注解，等价于 `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`。启动类标志，触发自动配置与包扫描 | 只能放在**主启动类**上，且该类必须位于所有业务包的**最外层**（`com.sky`），否则扫描不到子包 | `SkyApplication` |
| `@EnableTransactionManagement` | 1 | 开启**注解式事务**，让 `@Transactional` 生效 | 放在启动类或配置类；Spring Boot 的 `DataSourceTransactionManager` 自动配置了事务管理器，一般不需要自己定义 | `SkyApplication` |
| `@EnableCaching` | 1 | 开启**注解式缓存**，让 `@Cacheable` / `@CacheEvict` 生效 | 不写它，缓存注解会被静默忽略 | `SkyApplication` |
| `@Configuration` | 7 | 声明配置类，等价于一个 XML 配置文件；被 CGLIB 代理，保证 `@Bean` 方法内部互调时返回同一实例 | 配置类本身也是 Bean，会被组件扫描；通常和 `@Bean` 成对出现 | `WebMvcConfiguration`、`RedisConfiguration`、`OssConfiguration`、`OpenApiConfiguration`、`PageHelperConfiguration`、`WebSocketConfiguration` |
| `@Bean` | 7 | 把**方法返回值**注册为容器中的 Bean，方法名默认即 Bean 名 | 用于注册**第三方类**（无法改源码加 `@Component`）；方法参数会自动按类型注入依赖 | `RedisConfiguration#redisTemplate(RedisConnectionFactory)`、`OssConfiguration#aliOssUtil(AliOssProperties)`、`WebSocketConfiguration#serverEndpointExporter()` |
| `@Component` | 11 | 通用组件注解，标记类交由 Spring 管理，是 `@Service`/`@Controller`/`@Repository` 的元注解 | 用在**不属于三层架构**的类上：拦截器、切面、定时任务、WebSocket 端点、配置属性类 | `JwtTokenAdminInterceptor`、`AutoFIllAspect`、`OrderTask`、`WebSocketServer`、`JwtProperties` |
| `@Service` | 10 | 语义化 `@Component`，标记**业务层**实现类 | 建议加在 `impl` 实现类上，接口上不加；事务/缓存代理作用于它生成的 Bean | `DishServiceImpl`、`OrderServiceImpl`、`SetmealServiceImpl` |
| `@Autowired` | 63 | 按**类型**自动注入依赖，由 `AutowiredAnnotationBeanPostProcessor` 处理 | 项目全部是**字段注入**；按类型找不到唯一 Bean 时配合 `@Qualifier` 指定名字，或改构造器注入 | 各 Controller / ServiceImpl / `WebMvcConfiguration` |
| `@ConditionalOnMissingBean` | 1 | 条件装配：容器中**不存在**该类型 Bean 时才创建 | 常配合 `@Bean` 做"默认实现兜底"，允许使用者自定义覆盖 | `OssConfiguration` 的 `aliOssUtil` |

## 2. 配置属性类

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@ConfigurationProperties` | 3 | 把 `application.yml` 中**某一前缀下的一批配置**批量绑定到 Java 字段（`prefix` + 字段名松散匹配） | 类上要同时有 `@Component`（或 `@EnableConfigurationProperties`）才会成为 Bean；字段名支持 `access-key-id` → `accessKeyId` 松散绑定；需要 setter（故配 `@Data`） | `JwtProperties`(`sky.jwt`)、`AliOssProperties`(`sky.alioss`)、`WeChatProperties`(`sky.wechat`) |
| `@Value` | 2 | 注入**单个**配置值，支持 `${key}` 占位符与 SpEL | 适合零散配置；字段多时改用 `@ConfigurationProperties` | `OrderServiceImpl#shopAddress`、`#ak` |

## 3. Web 请求映射

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@RestController` | 18 | `@Controller` + `@ResponseBody`，方法返回值直接序列化为 JSON 写入响应体 | 写 REST 接口用它，不必再给每个方法加 `@ResponseBody`；括号里可指定 **Bean 名**解决同名类冲突 | `DishController("userDishController")`（与 admin 包同名类区分） |
| `@RequestMapping` | 19 | 映射请求路径，可限定 `method`/`consumes`/`produces` | 类级别**建议只写路径**做前缀，方法级写具体 HTTP 方法 | `@RequestMapping("/admin/employee")` |
| `@GetMapping` | 34 | 等价 `@RequestMapping(method = GET)`，用于查询 | 路径相对类级前缀；`/page` 这类固定后缀直接写在括号里 | `@GetMapping("/page")` |
| `@PostMapping` | 17 | 等价 `@RequestMapping(method = POST)`，用于新增/登录等 | 新增通常无路径（映射到类路径本身） | `EmployeeController#save`、`#login` |
| `@PutMapping` | 15 | 等价 `@RequestMapping(method = PUT)`，用于更新 | REST 语义上更新用 PUT，项目也用它做 `editPassword` 这类动作 | `EmployeeController#update` |
| `@DeleteMapping` | 5 | 等价 `@RequestMapping(method = DELETE)`，用于删除 | 批量删除常配合 `@RequestParam List<Long> ids` 接收 `?ids=1,2,3` | `DishController#delete`、`SetmealController#delete` |

## 4. 请求参数绑定

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@RequestBody` | 22 | 读取请求体（JSON），反序列化为对象 | 一个方法**只能有一个** `@RequestBody`；GET 请求一般不用 | `save(@RequestBody EmployeeDTO dto)` |
| `@PathVariable` | 17 | 取 URI 模板变量 `/{id}` 的值 | 变量名与方法参数名一致时可省略 value；不一致必须写 `@PathVariable("id")`；省略时依赖编译参数 `-parameters`，否则报错 | `get(@PathVariable("id") Long id)`、`getById(@PathVariable Long id)` |
| `@RequestParam` | 2 | 取 query string / 表单参数 | 与参数同名可省略；`?ids=1,2` 可直接绑定 `List<Long>`（逗号分隔）；可设 `required=false`、`defaultValue` | `delete(@RequestParam List<Long> ids)` |
| `@DateTimeFormat` | 10 | 指定**单个参数**的日期格式，用于 query/表单字符串 → `LocalDate/LocalDateTime` 转换 | 只作用于**非 JSON** 入参；JSON 请求体要用 `@JsonFormat` | `ReportController` 的 `@DateTimeFormat(pattern="yyyy-MM-dd") LocalDate begin` |

## 5. 异常处理

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@RestControllerAdvice` | 1 | `@ControllerAdvice` + `@ResponseBody`，声明**全局异常处理器**，作用于所有 Controller | 一个应用建议只有一个，按异常类型分方法 | `GlobalExceptionHandler` |
| `@ExceptionHandler` | 2 | 标注处理某个异常类型的方法 | 括号里的异常类型即**匹配条件**，方法参数即捕获到的异常；匹配采取**最具体优先**，`BaseException` 兜业务异常，`SQLIntegrityConstraintViolationException` 兜唯一键冲突 | `exceptionHandler(BaseException ex)`、`exceptionHandler(SQLIntegrityConstraintViolationException ex)` |

## 6. 事务与缓存

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@Transactional` | 7 | 声明式事务，方法执行前开启事务，正常返回提交、抛 `RuntimeException` 回滚 | 默认只对 `RuntimeException`/`Error` 回滚，受检异常需 `rollbackFor = Exception.class`；**同类内部自调用会绕过代理导致失效**；加在 public 方法上 | `DishServiceImpl`（保存菜品+口味）、`SetmealServiceImpl`、`OrderServiceImpl` |
| `@Cacheable` | 1 | 先查缓存，未命中再执行方法并写入缓存 | `cacheNames` 指定缓存区，`key` 用 SpEL（`#参数名`）；返回值为 `null` 时默认不缓存 | `user` 端 `SetmealController#list`：`@Cacheable(cacheNames="setmealCache", key="#categoryId")` |
| `@CacheEvict` | 4 | 方法执行后清除缓存，保证一致性 | `key` 精确清除某条；`allEntries = true` 清空整个 `cacheNames` | admin 端 `SetmealController` 的 `save`（精确清）、`delete/update/startOrStop`（`allEntries=true` 全清） |

## 7. AOP

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@Aspect` | 1 | 声明切面类，配合 `@Component` 注册为 Bean | 需引入 `spring-boot-starter-aop`；类上再加 `@Component` 才会被扫描 | `AutoFIllAspect` |
| `@Pointcut` | 1 | 定义可复用的切点表达式 | 方法体为空，仅作表达式载体；可 `&&`、`||`、`!` 组合 | `@Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")` |
| `@Before` | 1 | 前置通知，在目标方法执行**前**运行 | 参数 `JoinPoint` 可拿到方法签名、注解、实参，用于反射填充字段 | `AutoFIllAspect#autoFill(JoinPoint)` |

## 8. 定时任务

| 注解 | 次数 | 作用 | 用法要点 | 项目实例 |
| --- | --- | --- | --- | --- |
| `@Scheduled` | 6 | 按 cron / fixedRate / fixedDelay 周期执行方法 | `cron` 六位：`秒 分 时 日 月 周`；`0/5 * * * * ?` 表示每 5 秒；方法必须**无参、返回 void**、所在类是 Bean | `OrderTask`（超时订单、派送中订单）、`MyTask`、`WebSocketTask` |

> ⚠️ **本项目隐患**：全项目搜索不到 `@EnableScheduling`，Spring Boot 不会自动开启定时任务，因此 `@Scheduled` 实际**不会触发**。如需生效，在 `SkyApplication` 上加 `@EnableScheduling`。学习时注意：`@Scheduled` 与 `@EnableXxx` 是"开关 + 使用"的固定搭配，同类还有 `@Async`↔`@EnableAsync`、`@Cacheable`↔`@EnableCaching`。

---

## 9. 非 Spring 注解（附：别混淆）

这些注解常与 Spring 注解混排在同一文件里，但**不是 Spring 提供的**。

| 注解 | 来源 | 次数 | 作用 |
| --- | --- | --- | --- |
| `@Data` | Lombok | 55 | 生成 getter/setter/toString/equals/hashCode |
| `@Builder` | Lombok | 28 | 生成建造者 `Xxx.builder().a(1).build()` |
| `@NoArgsConstructor` | Lombok | 30 | 生成无参构造（MyBatis/Jackson 反射需要） |
| `@AllArgsConstructor` | Lombok | 31 | 生成全参构造（`@Builder` 依赖它） |
| `@Slf4j` | Lombok | 32 | 生成 `private static final Logger log` |
| `@Override` | Java 内置 | 45 | 编译期校验重写，防止签名写错 |
| `@Target` / `@Retention` | Java 元注解 | 1 / 1 | 定义自定义注解的作用范围和保留策略 |
| `@AutoFill` | **项目自定义** | 6 | 标记 Mapper 方法自动填充 `create_time`/`update_time` 等公共字段 |
| `@Mapper` | MyBatis | 11 | 标记 Mapper 接口，由 MyBatis 生成代理实现 |
| `@Select` / `@Insert` / `@Update` / `@Delete` | MyBatis | 19 / 4 / 3 / 7 | 在接口方法上直接写 SQL |
| `@Tag` / `@Operation` / `@Schema` | Swagger(OpenAPI 3) | 17 / 69 / 8 | 生成接口文档的分组名、接口说明、字段说明 |
| `@JsonFormat` | Jackson | 3 | 指定 JSON 序列化/反序列化的日期格式 |
| `@ServerEndpoint` | Jakarta WebSocket | 1 | 声明 WebSocket 端点 URI |
| `@OnOpen` / `@OnMessage` / `@OnClose` | Jakarta WebSocket | 1 / 1 / 1 | 连接建立 / 收到消息 / 连接关闭回调 |
| `@PathParam` | Jakarta WebSocket | 3 | 取 WebSocket URI 中的 `{sid}` |

### 最容易混的三组

| 易混 | 区别 |
| --- | --- |
| `@DeleteMapping` vs `@Delete` | 前者是 **Spring MVC** 映射 HTTP DELETE；后者是 **MyBatis** 写 DELETE SQL |
| `@PathVariable` vs `@PathParam` | 前者取 **HTTP** URI 变量（`/admin/{id}`）；后者取 **WebSocket** 端点变量（`/ws/{sid}`） |
| `@DateTimeFormat` vs `@JsonFormat` | 前者管 **query/表单** 字符串转日期；后者管 **JSON body** 日期格式化 |

---

## 10. 学习路线建议

按"一个请求怎么走完全程"的顺序读代码，比孤立背注解有效得多：

```text
SkyApplication              @SpringBootApplication / @EnableTransactionManagement / @EnableCaching
  ↓ 启动装配
config/*Configuration       @Configuration / @Bean / @ConditionalOnMissingBean
properties/*Properties      @ConfigurationProperties
  ↓ 收到请求
interceptor/Jwt*Interceptor @Component（实现 HandlerInterceptor）
  ↓
controller/**Controller     @RestController / @RequestMapping / @GetMapping / @RequestBody ...
  ↓
service/impl/*ServiceImpl   @Service / @Transactional / @Cacheable / @CacheEvict
  ↓
mapper/*Mapper              @Mapper / @Select ... + 自定义 @AutoFill
  ↓ 切面拦截
aspect/AutoFIllAspect       @Aspect / @Pointcut / @Before
  ↓ 出错时
handler/GlobalExceptionHandler  @RestControllerAdvice / @ExceptionHandler
```

### 三个高频坑

1. **代理失效**：`@Transactional` / `@Cacheable` 依赖代理，同一个类里 `this.methodB()` 调用不会经过代理，注解失效。
2. **`@Scheduled` 不生效**：忘记 `@EnableScheduling`（本项目就是这种情况）。
3. **`@PathVariable` 省略 value**：依赖编译时 `-parameters`。IDE 能跑、Maven 打包后报找不到参数名，就是这里。
