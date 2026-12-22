## zhlch-redis-new-features [简体中文](https://github.com/zhlch-framework/zhlch-redis-plus/blob/zhlch-redis-V3.5/README.zh-CN.md)

* **Increx**, **ifeq/ifne**, etc. are implemented by zhlch-redis-new-features.
* Purpose: Let not the latest version springboot 3.0-4+ have the commonly used new features of the latest version Redis.
* **Version Correspondence**
  * Springboot:**3.0-3.5** can only use "zhlch-redis-new-features":"**V3.5**-1.0.0-SNAPSHOT".
  * Springboot:**4.0** can only use "zhlch-redis-new-features":"**V4.0**-1.0.0-SNAPSHOT".
  * Springboot:**4.1+** can only use "zhlch-redis-new-features":"**V4.1**-1.0.0-SNAPSHOT".

---

### Version Correspondence（Implemented New Features）

|                         | zhlch-redis 3.0.x-4.2.0 | spring-data-redis 4.1.x-4.2.0 | 3.5.x-4.0.x | 3.0.x-3.4.x |
| ----------------------- | ----------------------- | ----------------------------- | ----------- | ----------- |
| **increx**              | ✅️                       | ❌️                             | ❌️           | ❌️           |
| expiretime/pexpiretime  | ✅️                       | ❌️                             | ❌️           | ❌️           |
| set/delex **ifeq/ifne** | ✅️                       | ✅️                             | ❌️           | ❌️           |
| set/getex exat/pxat     | ✅️                       | ✅️                             | ❌️           | ❌️           |
| set get                 | ✅️                       | ✅️                             | ❌️           | ❌️           |
| (p)expire(at) gt/lt     | ✅️                       | ✅️                             | ✅️           | ❌️           |

---

### How To Start

#### 1、Add Dependencies

* pom.xml

```xml
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>${java.version}</maven.compiler.source>
    <maven.compiler.target>${java.version}</maven.compiler.target>
    
    <lettuce.version>7.8.0.RELEASE</lettuce.version>
    <!-- Netty4.1.x.Final is incompatibale with lettuce7.x, but netty(4.2.0.Final)+. -->
    <netty.version>4.2.20.Final</netty.version>
</properties>

<repositories>
    <!-- When pull snapshot, must enable snapshot. -->
    <repository>
        <!-- The id below and the mirror.id in "maven installation directory"\conf\settings.xml
            must be the same. -->
        <id>central-portal-snapshots</id>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <snapshots>
            <enabled>true</enabled>
            <!-- Always means pull from remote every time. -->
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
        <version>V3.5-1.0.0-SNAPSHOT</version>  <!-- If springboot: 3.0-3.5 -->
        <!-- <version>V4.0-1.0.0-SNAPSHOT</version>  If springboot: 4.0 -->
        <!-- <version>V4.1-1.0.0-SNAPSHOT</version>  If springboot: 4.1+ -->
    </dependency>
</dependencies>
```

#### 2、Startup Class

* ZhlchCashTestController.valkeyVersion or redisVersion must be 7.0+, or do not use TestController.
* If the version is higher than 8.0, must set the version field, or the latest features, increx and "set/delex ifeq/ifne", cannot be tested.

```java
@SpringBootApplication
@ComponentScan(basePackages = {<Replace with your package(s) of Application class file like "com.zhlch">}, basePackageClasses = {ZhlchCashConfig.class,
    	ZhlchCashTestController.class  // Test only
})
public class RedisTestApplication
{
	public static void main(String[] args)
	{
        ZhlchCashTestController.valkeyVersion = "9.2";  // Test only. Must be placed before SpringApplication.run()
		// TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(RedisTestApplication.class, args);
	}
}
```

#### 3、application.yml

```yml
spring:
  data:
    redis:  # will be overridden by: since 4.0 @Bean LettuceClientConfigurationBuilderCustomizer
      password: 
      host: 192.168.100.?
      port: 6379
#      cluster:
#        nodes:
#          - 192.168.100.?:6379
#          - 192.168.100.?:?
#          - 192.168.100.?:?
      connect-timeout: 1000  # Unit: ms. Default: 10s.
      # Timeout of executing 1 command. Unit：ms, Default: 60s. Include read and write command.
      # (The comment, "Read timeout.", of spring-data-redis is wrong.)
      timeout: 1000
```

* Get/Post "localhost:8080/test/redis" for the test of all implemented Redis commands in class, RedisService.
  * 1400 Redis commands take 400-450ms.


```java
@RequestMapping("test/redis")
```

```java
@RequestMapping("test/redis/pipeline")
```

---

### How To Use zhlch-redis

#### SET IFEQ Demo

* You can use "set/delex ifeq/ifne" to do CAS atomic operation.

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

#### INCREX Demo

* You can use "increx" to implement the sense of rate limiting(EX ENX) and inventory calculation(lbound/ubound).

```java
boolean usingFuncInterface = true;
boolean noLbound = true;

@RequestMapping("test/redis/increx")
public void redisIncrexTest()
{
    String key = "test:increx";
    Integer delta = 10, lbound = noLbound ? null : 0, ubound = 15;
    // The meanings of saturate and enx are in Javadoc.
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
    // The return value of "IncrEx()" and value of "get()" must be the same.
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
    // The return value of "IncrEx()" and value of "get()" must be the same.
    log.info("increment={}, returnValueOfIncrEx={}, valueOfGet={}",
            increxValue.getIncrement(),  // 5 because saturate is true, or increment is 0.
            increxValue.getValue(),  // 15 because ubound is 15.
            // GET test:increx
            redisService.get(key));  // 15 because ubound is 15.
    // DEL(UNLINK) test:increx
    redisService.del(key);
}
```

---

### How To Config ReadFrom

* ReadFrom means using which Redis node to read.
* Because springboot 3.4 or lower cannot config ReadFrom easily, Zhlch provided the configuration.
* Optional Arguments
  * If you do not have replica Redis database, just use the default, ReadFrom.UPSTREAM.
  * ReadFrom.REPLICA_PREFERRED, ReadFrom.UPSTREAM_PREFERRED, ReadFrom.ANY_REPLICA and ReadFrom.UPSTREAM are recommended.
  * ReadFrom.REPLICA is strongly not recommended. Please use ReadFrom.ANY_REPLICA instead.

```java
@Bean
public ReadFrom zhlchReadFrom() {
    return ReadFrom.REPLICA_PREFERRED;
}
```

---

### How To Config JsonSerializer

#### 1、Create The RedisSerializer Bean

* @Bean public RedisSerializer<?> zhlchRedisValueSerializer()
* Tips: Import the classes related to Jackson from com.fastxml.jackson.databind, but tools.jackson.databind since springboot4.0.

```java
@Configuration
public class RedisJsonSerializerConfig
{
    @Bean
    public RedisSerializer<?> zhlchRedisValueSerializer()
    {
        return new DefaultTypingRedisSerializer<>(
                new ObjectMapper().activateDefaultTyping(LaissezFaireSubTypeValidator.instance,  // Test only
                                ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY)
                        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)  // Default: true
                        .enable(SerializationFeature.INDENT_OUTPUT)  // Default: false
        );
    }
}
```

#### 2、Update Startup Class

* Add RedisJsonSerializerConfig.class to the field, basePackageClasses, of @ComponentScan.
* Update the test only fields, ZhlchCashTestController.testValue and testValue2.

```java
@SpringBootApplication
@ComponentScan(basePackageClasses = {ZhlchCashConfig.class, RedisJsonSerializerConfig.class,
    	ZhlchCashTestController.class  // Test only
})
public class RedisTestApplication
{
	public static void main(String[] args)
	{
        // The 3 lines of code below is test only. Must be placed before SpringApplication.run()
        ZhlchCashTestController.valkeyVersion = "9.2";
        ZhlchCashTestController.testValue = new TestPerson(1L, "test1");
        ZhlchCashTestController.testValue2 = new TestPerson(2L, "test2");

		// TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(RedisTestApplication.class, args);
	}
}
```

---

### New Features Since What Redis Version

|                     | Redis | Valkey        | lettuce | spring-data-redis   |
| ------------------- | ----- | ------------- | ------- | ------------------- |
| **increx**          | 8.8   | 9.2           | 7.6     | ❌️(The latest 4.2.0) |
| delex **ifeq/ifne** | 8.4   | 9.0/9.2       | 7.1     | 4.1                 |
| set **ifeq/ifne**   | 8.4   | 8.1           | 7.1     | 4.1                 |
| (p)expiretime       | 7.0   | Same as Redis | 6.2     | ❌️(The latest 4.2.0) |
| (p)expire(at) gt/lt | 7.0   | Same as Redis | 6.2     | 3.5                 |
| set get (exat/pxat) | 6.2   | Same as Redis | 6.1     | 4.1                 |
| getex/getdel        | 6.2   | Same as Redis | 6.1     | 2.6                 |
| set keepttl         | 6.0   | Same as Redis | 5.3     | 2.4                 |

* The official website documentation of Redis commands: [Commands | Docs](https://redis.io/docs/latest/commands/)
* Download Redis: [Releases · redis/redis](https://github.com/redis/redis/releases)
* Download Valkey: [Releases · valkey-io/valkey · GitHub](https://github.com/valkey-io/valkey/releases)

| spring-data-redis | lettuce        | Redis                 |
| ----------------- | -------------- | --------------------- |
| 4.2.0             | 7.8            | 8.8 (lettuce7.6+)     |
| 4.1.x             | 7.5            | 8.4 (lettuce7.1+)     |
| 3.0.x-4.0.x       | 6.2+ and < 7.0 | 6.x/7.0 (lettuce6.2+) |
| 2.5.x-2.7.x       | 6.1            | -                     |

* springboot4.0.x does not implement all commonly used new feature of Redis6.x,
  		but lettuce6.2 has implemented all commonly used new feature of Redis7.0.

---

## Detailed Description

### Implemented New Features

* I had implemented a number of commands which have not implemented by the **latest version** spring-data-redis 4.2.0.

<ol>
     <li>increx (Include arguments, byint/byfloat lbound ubound saturate ex/px/exat/pxat/persist enx.)</li>
     <li>setGet(key, value) without any other argument</li>
     <li>expiretime/pexpiretime</li>
</ol>

---

* I had implemented a number of commands which have not implemented by spring-data-redis 4.0.x.

<ol>
     <li>set ifeq/ifne keepttl</li>
     <li>set get</li>
     <li>set, getex with argument, exat/pxat. (Original only has argument, ex/px.)</li>
     <li>delex ifeq/ifne</li>
</ol>

---

* I had implemented 1 command which have not implemented by spring-data-redis 3.4.x.

<ol>
     <li>expire with argument, gt/lt</li>
</ol>

---

### Module Dependency Relations

* zhlch-redis-new-features => (zhlch-redis-all, zhlch-test-cash) => zhlch-cash-distribute
* zhlch-redis-all => (zhlch-cash-distribute, zhlch-cash-json)
  * zhlch-redis-new-features and zhlch-redis-all: These are only responsible for depending zhlch-cash-distribute of the corresponding version.

* zhlch-cash-distribute => zhlch-redis-core => spring-data-redis-plus-core => zhlch-redis-compatibility
  * zhlch-cash-distribute: Include the class, RedisService.
  * => zhlch-redis-core: Core implementations
    * => zhlch-redis-core-V current => ... => zhlch-redis-core-V highest
  * => spring-data-redis-plus-core: Core implementations
  * => zhlch-redis-compatibility: Solve the problem of compatibility.（The same code of RedisService in different versions can simplify the duplicated code.）
    * => zhlch-redis-compatibility-V highest => ... => zhlch-redis-compatibility-V lowest
  * => zhlch-common-core: Utility class

---

### Core Class

#### Inherited Relations

* ZhlchRedisTemplate V lowest => ... => ZhlchRedisTemplate V highest => ZhlchRedisTemplate ==> implement ==> ZhlchRedisOperations, ZhlchRedisOperations V highest, ..., ZhlchRedisOperations V lowest => RedisOperations
* ZhlchRedisTemplate => RedisTemplate

#### Called Relations

* RedisService => ZhlchRedisOperationsVx.x/ZhlchValueOperationsVx.x => LettuceKeyCommandsVx.x/LettuceStringCommandsVx.x => io.lettuce