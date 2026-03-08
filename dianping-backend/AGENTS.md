# 项目概览

## 项目简介
**hm-dianping**（黑马点评）是一个基于 Spring Boot 开发的仿大众点评后端系统，实现了商户管理、探店笔记、优惠券秒杀等核心功能。

## 技术栈

### 核心框架
- **Spring Boot**: 2.7.3
- **JDK**: 17

### 数据存储
- **MySQL**: 5.7 (主数据库)
- **Redis**: 用于缓存、分布式锁、会话管理等

### 持久层
- **MyBatis-Plus**: 3.4.3 (增强 MyBatis)
- **MySQL Connector**: 5.1.47

### 消息队列
- **Apache RocketMQ**: 2.2.3
  - 生产者组: `springboot_producer_group`
  - 消费者组: `springboot_consumer_group`
  - 用于订单取消等异步处理

### 工具库
- **Hutool**: 5.7.17 (Java 工具库)
- **Lombok**: 1.18.38 (代码简化)
- **Commons Pool2**: Redis 连接池

### 项目架构
```
src/main/java/com/hmdp/
├── config/          # 配置类（MyBatis、RocketMQ、异常处理）
├── controller/      # REST API 控制器
├── dto/            # 数据传输对象
├── entity/         # 实体类
├── events/         # 事件对象（如取消订单）
├── exception/      # 异常定义
├── listeners/      # RocketMQ 消息监听器
├── mapper/         # MyBatis Mapper 接口
├── service/        # 业务逻辑层
└── utils/          # 工具类（常量、密码编码器、雪花ID生成器等）
```

## 数据库设计

### 核心表
- `tb_user`: 用户基本信息
- `tb_user_info`: 用户详细信息
- `tb_shop`: 商铺信息
- `tb_shop_type`: 商铺类型
- `tb_blog`: 探店笔记（含图片、点赞、评论）
- `tb_blog_comments`: 博客评论（支持多级评论）
- `tb_follow`: 用户关注关系
- `tb_voucher`: 普通优惠券
- `tb_voucher_order`: 优惠券订单
- `tb_seckill_voucher`: 秒杀优惠券（含库存、生效时间等）

### 关键功能
1. **Redis 缓存策略**
   - 商铺信息缓存（TTL: 30分钟）
   - 缓存穿透保护（null 值缓存）
   - 基于 Lua 的分布式锁实现

2. **用户会话管理**
   - 登录验证码存储
   - Token 会话管理（TTL: 10小时）

3. **地理空间功能**
   - 使用 Redis GEO 存储商铺地理位置

4. **点赞与关注**
   - 基于 Set 实现点赞统计
   - 基于 Sorted Set 实现关注列表

5. **秒杀系统**
   - Lua 脚本保证原子性
   - Redis 库存管理
   - 异步订单处理（RocketMQ）

## 构建和运行

### 环境要求
- JDK 17+
- Maven 3.x
- MySQL 5.7+
- Redis 6.0+
- Apache RocketMQ 4.x+

### 快速启动

1. **启动依赖服务**
```bash
# 启动 MySQL
# 启动 Redis
# 启动 RocketMQ NameServer
nohup sh bin/mqnamesrv &

# 启动 RocketMQ Broker
nohup sh bin/mqbroker -n localhost:9876 &
```

2. **导入数据库**
```bash
mysql -u root -p < src/main/resources/db/hmdp.sql
```

3. **配置数据库连接**
编辑 `src/main/resources/application.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hmdp?useSSL=false&serverTimezone=UTC
    username: root
    password: your_password
  redis:
    host: localhost
    port: 6379
```

4. **编译打包**
```bash
mvn clean package -DskipTests
```

5. **运行应用**
```bash
java -jar target/dianping-backend-0.0.1-SNAPSHOT.jar
```

或使用 Maven:
```bash
mvn spring-boot:run
```

### 测试
```bash
# 运行单元测试
mvn test

# 运行特定测试类
mvn test -Dtest=SnowFlakeTest
```

## 开发规范

### 代码风格
- 使用 Lombok 简化代码（`@Data`, `@Slf4j` 等）
- 使用 MyBatis-Plus 的 `IService` 和 `ServiceImpl` 作为基础服务层
- Controller 层统一返回 `Result` 对象
- 使用 Builder 模式创建复杂对象（如事件对象）

### 异常处理
- 自定义异常：`BusinessException`
- 全局异常处理：`WebExceptionAdvice`
- 统一错误码和错误消息管理

### ID 生成策略
- 使用自定义的 SnowFlake 算法生成分布式 ID
- 配置类：`MybatisConfig` 中注册 `IdentifierGenerator`
- 实现类：`SnowFlakeGenerator`
- 基于 Redis 获取机器 ID（使用 Lua 脚本）

### RocketMQ 最佳实践
- 异步发送消息：使用 `asyncSend` 方法
- 重试机制：自定义 `RetryableSendCallback`（支持最大重试次数和延迟配置）
- 消息监听器：使用 `@RocketMQMessageListener` 注解
- Topic 示例：`cancel-order-topic`

### Redis Key 设计
所有 Redis Key 常量定义在 `RedisConstants` 类中：
- 登录相关：`login:code:`, `login:token:`
- 缓存相关：`cache:shop:`
- 锁相关：`lock:shop:`
- 秒杀相关：`seckill:stock:`
- 业务相关：`blog:liked:`, `feed:`, `shop:geo:`

### 配置说明
- 服务端口：8081
- 日志级别：`com.hmdp` 包下为 `debug`
- JSON 处理：忽略非空字段（`non_null`）
- Redis 连接池：使用 Lettuce，最大活跃连接 10

### 常见开发任务

**添加新的 Mapper**
1. 在 `src/main/java/com/hmdp/mapper/` 创建接口
2. 继承 `BaseMapper<Entity>`
3. 在 `src/main/resources/mapper/` 创建 XML 文件（如需要）

**添加新的 Service**
1. 在 `service/` 创建接口继承 `IService<Entity>`
2. 在 `service/impl/` 创建实现类继承 `ServiceImpl<Mapper, Entity>`
3. 使用 `@Service` 注解

**添加新的 Controller**
1. 在 `controller/` 创建类
2. 使用 `@RestController` 和 `@RequestMapping`
3. 注入对应的 Service
4. 返回 `Result` 对象

**添加新的 Redis Key 常量**
1. 在 `RedisConstants` 类中添加
2. 遵循命名规范：`模块:功能:`（如 `cache:shop:`）

## 测试说明

### 测试文件位置
- `src/test/java/com/hmdp/`

### 已有测试
- `SnowFlakeTest`: 测试雪花 ID 生成器

### 测试数据
- SQL 脚本：`src/main/resources/db/hmdp.sql`
- 包含测试用的商铺、用户、博客等数据

## 当前开发分支
- `dev_restore_message_1.0.0`: 消息恢复功能开发分支

## 注意事项
1. **数据库密码**: 配置文件中默认为 `root`，生产环境请修改
2. **Redis 密码**: 默认未设置密码，如需启用请取消注释配置
3. **RocketMQ NameServer**: 默认为 `localhost:9876`
4. **时区**: 数据库连接使用 UTC 时区
5. **Lua 脚本**: Redis Lua 脚本位于 `src/main/resources/lua/` 目录

## 相关资源
- 数据库初始化脚本：`src/main/resources/db/hmdp.sql`
- 应用配置：`src/main/resources/application.yaml`
- MyBatis Mapper XML：`src/main/resources/mapper/VoucherMapper.xml`
- Lua 脚本：`src/main/resources/lua/getMachineId.lua`