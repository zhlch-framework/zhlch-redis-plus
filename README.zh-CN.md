## zhlch-redis-new-features [English](https://github.com/zhlch-framework/zhlch-redis-plus/tree/zhlch-redis-V3.5#zhlch-redis-new-features)

* **Increx**, **ifeq/ifne** 等已被 zhlch-redis-new-features 实现
  * 目的：让非最新版本的 springboot 3.0-4+ 拥有 Redis 新版本常用命令

* **版本对应关系**
  * "zhlch-redis-new-features":"**V3.5**-1.0.0-SNAPSHOT" 对应 springboot:**3.0-3.5**
  * "zhlch-redis-new-features":"**V4.0**-1.0.0-SNAPSHOT" 对应 springboot:**4.0**
  * "zhlch-redis-new-features":"**V4.1**-1.0.0-SNAPSHOT" 对应 springboot:**4.1+**

---

### 版本对应关系（已实现新特性）

|        | zhlch-redis 3.0.x-4.2.0 | spring-data-redis 4.1.x-4.2.0 | 3.5.x-4.0.x | 3.0.x-3.4.x |
| ------ | ---- | ----------------------------- | ----------- | ----------- |
| **increx** | ✅️    | ❌️                             | ❌️           | ❌️           |
| expiretime/pexpiretime | ✅️ | ❌️ | ❌️ | ❌️ |
| set/delex **ifeq/ifne** | ✅️ | ✅️ | ❌️ | ❌️ |
| set/getex exat/pxat | ✅️ | ✅️ | ❌️ | ❌️ |
| set get | ✅️ | ✅️ | ❌️ | ❌️ |
| (p)expire(at) gt/lt | ✅️ | ✅️ | ✅️ | ❌️ |

---

### 如何使用

#### 1、添加依赖

* pom.xml

```xml
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>${java.version}</maven.compiler.source>
    <maven.compiler.target>${java.version}</maven.compiler.target>
    
    <lettuce.version>7.8.0.RELEASE</lettuce.version>
    <!-- netty4.1.x.Final 不能使用 lettuce7.x，最低可使用 netty4.2.0.Final -->
    <netty.version>4.2.20.Final</netty.version>
</properties>

<repositories>
    <!-- 拉取 snapshot 版本代码时，需开启 snapshot -->
    <repository>
        <!-- 同 maven 安装目录的 conf\settings.xml 中的 mirror.id -->
        <id>central-portal-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <snapshots>
            <enabled>true</enabled>
            <!-- always 指每次刷新时都从到远程仓库拉取代码 -->
            <!-- <updatePolicy>always</updatePolicy> -->
        </snapshots>
    </repository>
</repositories>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.lettuce</groupId>
            <artifactId>lettuce-core</artifactId>
            <version>${lettuce.version}</version>
        </dependency>

        <dependency>
            <groupId>io.netty</groupId>
            <artifactId>netty-all</artifactId>
            <version>${netty.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>io.github.zhlch-framework</groupId>
        <artifactId>zhlch-redis-new-features</artifactId>
        <version>V3.5-1.0.0-SNAPSHOT</version>  <!-- 对应 springboot: 3.0-3.5 -->
        <!-- <version>V4.0-1.0.0-SNAPSHOT</version>  对应 springboot: 4.0 -->
        <!-- <version>V4.1-1.0.0-SNAPSHOT</version>  对应 springboot: 4.1+ -->
    </dependency>
</dependencies>
```

#### 2、启动类

* ZhlchCashTestController.valkeyVersion 或 redisVersion 必须大于等于 7.0，否则不要使用 TestController
* 大于 8.0 时必须指定，才能测试最新特性 increx 和 set/delex ifeq/ifne

```java
@SpringBootApplication
@ComponentScan(basePackages = {<替换为你的 Application 类的包名，如"com.zhlch">},
        basePackageClasses = {ZhlchCashConfig.class,
                ZhlchCashTestController.class  // 仅测试的 controller 类
})
public class RedisTestApplication
{
	public static void main(String[] args)
	{
        ZhlchCashTestController.valkeyVersion = "9.2";  // 仅用于测试，必须在 SpringApplication.run() 之前
		// TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(RedisTestApplication.class, args);
	}
}
```

#### 3、application.yml

```yml
spring:
  data:
    redis:  # 会被代码覆盖: since 4.0 @Bean LettuceClientConfigurationBuilderCustomizer
      password: 
      host: 192.168.100.?
      port: 6379
#      cluster:
#        nodes:
#          - 192.168.100.?:6379
#          - 192.168.100.?:?
#          - 192.168.100.?:?
      connect-timeout: 1000  # 单位：毫秒，默认10秒
      timeout: 1000  # 执行1条命令的超时时间。单位：毫秒，默认1分钟。包括：读/写命令 (spring-data-redis 的"读命令的超时时间"注释有错)
```

* 测试所有在 RedisService 中实现的 Redis 命令：Get/Post "localhost:8080/test/redis" 
  * 执行 1400个 Redis 命令，耗时 400-450ms


```java
@RequestMapping("test/redis")
```

```java
@RequestMapping("test/redis/pipeline")
```

---

### 如何使用 zhlch-redis

#### SET IFEQ 示例

* 应用场景，例如：set/delex ifeq/ifne 做 CAS 原子操作

```java
@Slf4j
@RestController
public class DemoController
{
    @Autowired
    private RedisService redisService;

    @RequestMapping("test/redis/ifeq")
    public void redisIfeqTest()
    {
        String oldValue = "value1", setNewValue = "value2";
        String key = "test:ifeq", ifValueEqTo = setNewValue;
        // SET test:ifeq value1
        redisService.set(key, oldValue);
        // SET test:ifeq value2 IFEQ value2
        boolean isConditionMet = redisService.set_ifeq(key, setNewValue, ifValueEqTo);

        log.info("isConditionMet={}, value={}", isConditionMet,  // false
                // GET test:ifeq
                redisService.get(key));  // value1

        ifValueEqTo = oldValue;
        // SET test:ifeq value2 IFEQ value1 EX 60
        isConditionMet = redisService.set_ifeq_ex(key,
                setNewValue, ifValueEqTo, 60, TimeUnit.SECONDS);

        log.info("isConditionMet2={}, value={}", isConditionMet,  // true
                // GET test:ifeq
                redisService.get(key));  // value2
        // DEL(UNLINK) test:ifeq
        redisService.del(key);
    }
}
```

#### INCREX 示例

* 应用场景，例如：increx 做限流（EX ENX）和库存计算（lbound/ubound）

```java
boolean usingFuncInterface = true;
boolean noLbound = true;

@RequestMapping("test/redis/increx")
public void redisIncrexTest()
{
    String key = "test:increx";
    Integer delta = 10, lbound = noLbound ? null : 0, ubound = 15;
    // 参数 saturate 和 enx 的含义解释在 Javadoc 文档注释中
    boolean saturate = true, enx = true;
    // DEL(UNLINK) test:increx
    redisService.del(key);
    ZhlchIncrexValue<Integer> increxValue;
    
    // INCREX test:increx BYINT 10 UBOUND 15 SATURATE
    if (usingFuncInterface) {
        increxValue = redisService.incrEx(key, incrExSpec -> incrExSpec
                .incrBy(delta).bounds(lbound, ubound, saturate));
    } else {
        increxValue = redisService.incrEx(key, delta, lbound, ubound, saturate);
    }
    // IncrEx() 和 get() 的返回值一定相同
    log.info("increment={}, returnValueOfIncrEx={}, valueOfGet={}",
            increxValue.getIncrement(),  // 10
            increxValue.getValue(),  // 10
            // GET test:increx
            redisService.get(key));  // 10
    
    // INCREX test:increx BYINT 10 UBOUND 15 SATURATE EX 60 ENX
    if (usingFuncInterface) {
        increxValue = redisService.incrEx(key, incrExSpec -> incrExSpec
                .incrBy(delta).bounds(lbound, ubound, saturate)
                .expiration(Expiration.from(60, TimeUnit.SECONDS), enx));
    } else {
        increxValue = redisService.incrEx(key, delta, lbound, ubound, saturate,
                Expiration.from(60, TimeUnit.SECONDS), enx);
    }
    // IncrEx() 和 get() 的返回值一定相同
    log.info("increment={}, returnValueOfIncrEx={}, valueOfGet={}",
            increxValue.getIncrement(),  // 5 因为 saturate 为 true, 否则 increment 为 0
            increxValue.getValue(),  // 15 因为 ubound 上限是 15
            // GET test:increx
            redisService.get(key));  // 15 因为 ubound 上限是 15
    // DEL(UNLINK) test:increx
    redisService.del(key);
}
```

---

### 如何配置 ReadFrom

* ReadFrom 配置的是一个规则：读的时候读哪个 Redis 节点
* 因为 springboot 3.4 或更低时，不能简单的配置 ReadFrom，如配置参数，所以 Zhlch 提供了一个配置项
* 可选参数
  * 如果你没有 Redis 的从库，就使用默认值 ReadFrom.UPSTREAM 即可
  * 推荐使用 ReadFrom.REPLICA_PREFERRED, ReadFrom.UPSTREAM_PREFERRED, ReadFrom.ANY_REPLICA 和 ReadFrom.UPSTREAM
  * 强烈不推荐使用 ReadFrom.REPLICA，请务必用 ReadFrom.ANY_REPLICA 代替

```java
@Bean
public ReadFrom zhlchReadFrom() {
    return ReadFrom.REPLICA_PREFERRED;
}
```

---

### 如何配置 JsonSerializer

#### 1、创建用于序列化的 Bean

* @Bean public RedisSerializer<?> zhlchRedisValueSerializer()
* Tips: 所有跟 Jackson 有关的类都 import com.fastxml.jackson.databind 这个，而不是 since springboot4.0 的  tools.jackson.databind

```java
@Configuration
public class RedisJsonSerializerConfig
{
    @Bean
    public RedisSerializer<?> zhlchRedisValueSerializer()
    {
        return new DefaultTypingRedisSerializer<>(
                new ObjectMapper().activateDefaultTyping(LaissezFaireSubTypeValidator.instance,  // 只能在开发测试中使用
                                ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY)
                        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)  // 默认为 true
                        .enable(SerializationFeature.INDENT_OUTPUT)  // 默认为 false
        );
    }
}
```

#### 2、修改启动类

* 在 @ComponentScan 的 basePackageClasses 中，添加 RedisJsonSerializerConfig.class
* 修改仅测试的 ZhlchCashTestController.testValue 和 testValue2

```java
@SpringBootApplication
@ComponentScan(basePackageClasses = {ZhlchCashConfig.class, RedisJsonSerializerConfig.class,
    	ZhlchCashTestController.class  // 仅测试的 controller 类
})
public class RedisTestApplication
{
	public static void main(String[] args)
	{
        // 以下三行仅测试，且必须在 SpringApplication.run() 之前
        ZhlchCashTestController.valkeyVersion = "9.2";
        ZhlchCashTestController.testValue = new TestPerson(1L, "test 一");
        ZhlchCashTestController.testValue2 = new TestPerson(2L, "test 二");

		// TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(RedisTestApplication.class, args);
	}
}
```

---

### 新特性来自哪个 Redis 版本

|                     | Redis | Valkey   | lettuce | spring-data-redis |
| ------------------- | ----- | -------- | ------- | ----------------- |
| **increx**          | 8.8   | 9.2      | 7.6     | ❌️(最新版 4.2.0)   |
| delex **ifeq/ifne** | 8.4   | 9.0/9.2  | 7.1     | 4.1               |
| set **ifeq/ifne**   | 8.4   | 8.1      | 7.1     | 4.1               |
| (p)expiretime       | 7.0   | 同 Redis | 6.2     | ❌️(最新版 4.2.0)   |
| (p)expire(at) gt/lt | 7.0   | 同 Redis | 6.2     | 3.5               |
| set get (exat/pxat) | 6.2   | 同 Redis | 6.1     | 4.1               |
| getex/getdel        | 6.2   | 同 Redis | 6.1     | 2.6               |
| set keepttl         | 6.0   | 同 Redis | 5.3     | 2.4               |

* Redis 命令的官网文档: [Commands | Docs](https://redis.io/docs/latest/commands/)
* 下载 Redis: [Releases · redis/redis](https://github.com/redis/redis/releases)
* 下载 Valkey: [Releases · valkey-io/valkey · GitHub](https://github.com/valkey-io/valkey/releases)

| spring-data-redis | lettuce        | Redis                 |
| ----------------- | -------------- | --------------------- |
| 4.2.0             | 7.8            | 8.8                   |
| 4.1.x             | 7.5            | 8.4 (lettuce7.1+)     |
| 3.0.x-4.0.x       | 6.2+，且 < 7.0 | 6.x/7.0 (lettuce6.2+) |
| 2.5.x-2.7.x       | 6.1            | -                     |

* springboot4.0.x 并没有把所有的 Redis6.x 常用新特性实现，但 lettuce6.2 已实现所有 Redis7.0 常用新特性

---

## 详细说明

### 已实现新特性

* 已实现 “**最新版** spring-data-redis 4.2.0” 中未实现的 Redis 命令：

<ol>
     <li>increx (包含参数 byint/byfloat lbound ubound saturate ex/px/exat/pxat/persist enx.)</li>
     <li>无其他参数选项的 setGet(key, value)</li>
     <li>expiretime/pexpiretime</li>
</ol>
---

* 已实现 spring-data-redis 4.0.x 中未实现的 Redis 命令：

<ol>
     <li>set ifeq/ifne keepttl</li>
     <li>set get</li>
     <li>set, getex 设置过期时间 (原来只能设置过期时间间隔)</li>
     <li>delex ifeq/ifne</li>
</ol>
---

* 已实现 spring-data-redis 3.4.x 中未实现的 Redis 命令：

<ol>
     <li>带 gt/lt 参数的 expire</li>
</ol>

---

### 模块依赖关系

* zhlch-redis-new-features => (zhlch-redis-all, zhlch-test-cash) => zhlch-cash-distribute
* zhlch-redis-all => (zhlch-cash-distribute, zhlch-cash-json)
  * zhlch-redis-new-features 和 zhlch-redis-all 只负责依赖对应版本的 zhlch-cash-distribute

* zhlch-cash-distribute => zhlch-redis-core => spring-data-redis-plus-core => zhlch-redis-compatibility
  * zhlch-cash-distribute 包含 RedisService 类
  * => zhlch-redis-core 核心实现类
    * => zhlch-redis-core-V current => ... => zhlch-redis-core-V highest
  * => spring-data-redis-plus-core 核心实现类
  * => zhlch-redis-compatibility 解决兼容性问题（让不同版本的 RedisService 类相同，这样其代码可以只写一遍）
    * => zhlch-redis-compatibility-V highest => ... => zhlch-redis-compatibility-V lowest
  * => zhlch-common-core 工具类

---

### 核心类

#### 继承关系

* ZhlchRedisTemplate V lowest => ... => ZhlchRedisTemplate V highest => ZhlchRedisTemplate ==> implement ==> ZhlchRedisOperations, ZhlchRedisOperations V highest, ..., ZhlchRedisOperations V lowest => RedisOperations
* ZhlchRedisTemplate => RedisTemplate

#### 调用关系

* RedisService => ZhlchRedisOperationsVx.x/ZhlchValueOperationsVx.x => LettuceKeyCommandsVx.x/LettuceStringCommandsVx.x => io.lettuce

