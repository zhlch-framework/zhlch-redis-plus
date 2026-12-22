package com.zhlch.test;

import com.zhlch.cash.enums.ExpirationOptEnum;
import com.zhlch.cash.service.RedisService;
import com.zhlch.log.exception.AfterExceptionLogException;
import com.zhlch.log.exception.sys.illegal.IllegalSysArgumentException;
import com.zhlch.util.TimeUtil;
import jakarta.annotation.Nullable;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.V4_1.ZhlchRedisOperationsV4_1;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrexValue;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

import static com.zhlch.util.NumUtil.*;
import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;
import static com.zhlch.util.ObjUtil.requireTrueLegalArgument;
import static org.springframework.data.redis.core.V4_x.types.ExpirationUtil.isPrecise;

/**
 * @author zhlch
 * @date 2026/11/3
 */
@Slf4j
@RestController
public class ZhlchCashTestController
{
    @Autowired
    private RedisService redisService;

    public static String testKey = "test:3";
    // If you want to use obj(ValueSerializer needs to serialize JSON.),
    // you should create the bean, @Bean public RedisSerializer zhlchRedisValueSerializer().
    // 若想使用 obj(ValueSerializer 需序列化 JSON)，需要先 @Bean public RedisSerializer zhlchRedisValueSerializer()
    // public static Object testValue = new TestPerson(1L, "test");
    // public static Object testValue2 = new TestPerson(2L, "test");
    public static Object testValue = new TestPerson(1L, "test").toString();
    public static Object testValue2 = new TestPerson(2L, "test2").toString();

    @RequestMapping("test/redis/pipeline")
    public void redisPipelineTest()
    {
        List<Object> results = redisService.executePipelined(operations ->
        {
            operations.opsForValue().set(testKey, testValue, 10, TimeUnit.SECONDS);
            // // springboot4.1+ can use the next line code.
            // operations.opsForValue().set(TEST_KEY, testPerson, Expiration.from(10, TimeUnit.SECONDS));

            // The following code in pipeline will return null, so do not handle the return value here.
            // ***** The list result of these commands will be returned by redisService.executePipelined() in order. *****
            // 以下几行在 pipeline 中调用读/写的方法，都会在这返回 null，所以不要在这接收返回值
            // ***** 这些命令的读写结果在 redisTemplate.executePipelined() 的返回值 List 中(按执行顺序) *****
            operations.opsForValue().get(testKey);
            operations.getExpire(testKey);
            ((ZhlchRedisOperationsV4_1<String, Object>) operations).getExpireTime(testKey);
            operations.delete(testKey);
        });
        for (Object result : results) {
            // (true, TestPerson(id=1, name=test), 10, timestamp, 1) or (true, null, -2, timestamp, 1)
            log.info("executePipelined: {}", result);
        }

        // // Using genericExecute() which casts first is convenient. 使用 genericExecute() 先 cast 好，让编码更方便
        // List<Object> results = redisTemplate.executePipelined(new SessionCallback<Object>()
        // {
        //     @Override
        //     @SuppressWarnings("unchecked")
        //     public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException
        //     {
        //         return genericExecute((RedisOperations<String, Object>) operations);
        //     }
        //
        //     public Object genericExecute(RedisOperations<String, Object> operations) throws DataAccessException
        //     {
        //         operations.opsForValue().set(TEST_KEY, testValue, 10, TimeUnit.SECONDS);
        //         // //springboot 4.1+ can use the next line code.
        //         // operations.opsForValue().set(TEST_KEY, testPerson, Expiration.from(10, TimeUnit.SECONDS));
        //
        //         // The following code in pipeline will return null, so do not handle the return value here.
        //         // ***** The list result of these commands will be
        //         // returned by redisTemplate.executePipelined() in order. *****
        //         // 以下几行在 pipeline 中调用读/写的方法，都会在这返回 null，所以不要在这接收返回值
        //         // ***** 这些命令的读写结果在 redisTemplate.executePipelined() 的返回值 List 中(按执行顺序) *****
        //         operations.opsForValue().get(TEST_KEY);
        //         operations.getExpire(TEST_KEY);
        //         ((ZhlchRedisOperationsV4_1<String, Object>) operations).getExpireTime(TEST_KEY);
        //         operations.delete(TEST_KEY);
        //         return null;  // Do NOT update the line of code. 这行代码不要修改
        //     }
        // });
        // for (Object result : results) {
        //     // (true, TestPerson(id=1, name=test), 10, timestamp, 1) or (true, null, -2, timestamp, 1)
        //     log.info("executePipelined: {}", result);
        // }

        // // Casting frequently is not convenient. 频繁 cast 使得编码不太方便
        // List<Object> results = redisTemplate.executePipelined(new SessionCallback<>()
        // {
        //     @Override
        //     @SuppressWarnings("unchecked")
        //     public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException
        //     {
        //         operations.opsForValue().set((K) TEST_KEY, (V) testPerson, 10, TimeUnit.SECONDS);
        //         // // springboot4.1+ can use the next line code.
        //         // operations.opsForValue().set((K) TEST_KEY, (V) testPerson, Expiration.from(10, TimeUnit.SECONDS));
        //
        //         // The following code in pipeline will return null, so do not handle the return value here.
        //         // ***** The list result of these commands will be
        //         // returned by redisTemplate.executePipelined() in order. *****
        //         // 以下几行在 pipeline 中调用读/写的方法，都会在这返回 null，所以不要在这接收返回值
        //         // ***** 这些命令的读写结果在 redisTemplate.executePipelined() 的返回值 List 中(按执行顺序) *****
        //         operations.opsForValue().get(TEST_KEY);
        //         operations.getExpire((K) TEST_KEY);
        //         ((ZhlchRedisOperationsV4_1<K, V>) operations).getExpireTime((K) TEST_KEY);
        //         operations.delete((K) TEST_KEY);
        //         return null;  // Do NOT update the line of code. 这行代码不要修改
        //     }
        // });
        // for (Object result : results) {
        //     // (true, TestPerson(id=1, name=test), 10, timestamp, 1) or (true, null, -2, timestamp, 1)
        //     log.info("executePipelined: {}", result);
        // }
    }

    public static String redisVersion = null;
    public static Integer redisVersionInt = null;
    // public static Integer redisVersion = 8012;  // 8012 mean 8.12
    private final boolean isRedis8_8;  // redis8.8+, increx
    private final boolean isRedis8_4;  // redis8.4+, set/delex ifeq/ifne

    public static String valkeyVersion = null;
    public static Integer valkeyVersionInt = null;
    // public static Integer valkeyVersion = 9002;  // 9002 mean 9.2
    private final boolean isValkey9_2;  // Valkey9.2+, increx, delex ifne
    private final boolean isValkey9_0;  // Valkey9.0+, delex ifeq
    private final boolean isValkey8_1;  // Valkey8.1+, set ifeq/ifne

    public ZhlchCashTestController()
    {
        redisVersionInt = redisVersionInt == null ? parseVersion(redisVersion) : redisVersionInt;
        boolean isRedis = redisVersionInt != null;
        isRedis8_8 = isRedis && redisVersionInt >= 8008;
        isRedis8_4 = isRedis && redisVersionInt >= 8004;

        valkeyVersionInt = valkeyVersionInt == null ? parseVersion(valkeyVersion) : valkeyVersionInt;
        boolean isValkey = valkeyVersionInt != null;
        isValkey9_2 = isValkey && valkeyVersionInt >= 9002;
        isValkey9_0 = isValkey && valkeyVersionInt >= 9000;
        isValkey8_1 = isValkey && valkeyVersionInt >= 8001;
    }

    /** <pre>
     * Redis8.8 636-write-command 768-read-command in total (take 400-450ms)
     * Redis8.4 249-write-command 274-read-command in total (take 175ms)
     * Redis7   171-write-command 222-read-command in total (take 125ms)</pre>
     * <ol>
     *      <li>incr  396-write-command 500-read-command</li>
     *      <li>set   128-write-command 117-read-command</li>
     *      <li>expire 76-write-command 116-read-command</li>
     *      <li>get    19-write-command  25-read-command</li>
     *      <li>del    17-write-command  10-read-command</li>
     * </ol>
     */
    @Deprecated
    @RequestMapping("test/redis")
    public void redisTest()
    {
        redisIncrTest(testKey);  // 9-write-command 6-read-command
        if (isRedis8_8 || isValkey9_2) {
            log.info("Doing \"increx\" test. (Redis 8.8+ or Valkey 9.2+)");
            redisIncrExTest(testKey);  // 23-write-command 14-read-command
            redisIncrEx_boundsTest(testKey);  // 88-write-command 72-read-command
            redisIncrEx_exTest(testKey);  // 192-write-command 288-read-command
            redisIncrEx_enxTest(testKey);  // 84-write-command 120-read-command: Include IncrEx_persistTest
        }

        log.info("Doing \"set nx/xx ex/exat/px/pxat/keepttl\" test.");
        redisSetTest(testKey, testValue);  // 2-write-command 3-read-command: Include the read command, ttl.
        redisSet_keepttlTest(testKey, testValue);  // 2-write-command 2-read-command

        redisSet_exTest(testKey, testValue);  // 5-write-command 10-read-command: Include the read commands, ttl/pttl.
        // 5-write-command 10-read-command: Include the read commands, expireTime/pexpireTime.
        redisSet_exAtTest(testKey, testValue);

        redisSet_nxTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
        redisSet_nx_exTest(testKey, testValue);  // 15-write-command 20-read-command: Include the read commands, ttl/pttl.
        redisSet_xxTest(testKey, testValue, testValue2);  // 4-write-command 2-read-command
        // 20-write-command 20-read-command: Include the read commands, ttl/pttl.
        redisSet_xx_exTest(testKey, testValue, testValue2);

        if (isRedis8_4 || isValkey8_1) {
            log.info("Doing \"set ifeq/ifne get ex/px\" test. (Redis 8.4+ or Valkey 8.1+)");
            redisSet_ifeqTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
            // 15-write-command 10-read-command: Include the read commands, ttl/pttl.
            redisSet_ifeq_exTest(testKey, testValue, testValue2);
            redisSet_ifeq_getTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
            // 15-write-command 10-read-command: Include the read commands, ttl/pttl.
            redisSet_ifeq_get_exTest(testKey, testValue, testValue2);

            redisSet_ifneTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
            // 15-write-command 10-read-command: Include the read commands, ttl/pttl.
            redisSet_ifne_exTest(testKey, testValue, testValue2);
            redisSet_ifne_getTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
            // 15-write-command 10-read-command: Include the read commands, ttl/pttl.
            redisSet_ifne_get_exTest(testKey, testValue, testValue2);
        }

        log.info("Doing \"expire/expireAt/pexpire/pexpireAt nx/xx/gt/lt, persist\" test.");
        redisExpireOptionTest(testKey, testValue);  // 24-write-command 40-read-command: Include the read command, ttl.
        // 30-write-command 40-read-command: Include the read command, expireTime.
        redisExpireAtOptionTest(testKey, testValue);

        // 8-write-command 12-read-command: Include the read commands, ttl/pttl.
        redisExpireText(testKey, testValue);
        // 8-write-command 12-read-command: Include the read commands, expireTime/pexpireTime.
        redisExpireAtText(testKey, testValue);
        // 6-write-command 12-read-command: Include the read commands, ttl/expireTime.
        redisPersistTest(testKey, testValue);


        log.info("Doing \"getex ex/exat/px/pxat/persist\" test.");
        redisGetExTest(testKey, testValue);  // 6-write-command 10-read-command: Include the read commands, ttl/pttl.
        // 6-write-command 10-read-command: Include the read commands, expireTime/pexpireTime.
        redisGetEx_atTest(testKey, testValue);
        // 2-write-command 1-read-command: Include the read command, expireTime.
        redisGetEx_persistTest(testKey, testValue);
        log.info("Doing \"set get, get del, del(unlink)\" test.");
        redisSet_getAndGetDelTest(testKey, testValue, testValue2);  // 5-write-command 4-read-command


        redisDelTest(testKey, testValue);  // 4-write-command 2-read-command: Include the read command, exists.
        redisDelListTest(testKey, testValue);  // 7-write-command 4-read-command
        if (isRedis8_4 || isValkey9_0) {
            log.info("Doing \"delex ifeq\" test. (Redis 8.4+ or Valkey 9.0+)");
            redisDelEx_ifeqTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
        }
        if (isRedis8_4 || isValkey9_2) {
            log.info("Doing \"delex ifne\" test. (Redis 8.4+ or Valkey 9.2+)");
            redisDelEx_ifneTest(testKey, testValue, testValue2);  // 3-write-command 2-read-command
        }
        log.info("\n=========================\n Successfully completed all Redis test!\n=========================");
    }

    private static Integer parseVersion(@Nullable String version)
    {
        if (version == null) {
            return null;
        }
        String[] versionArr = version.split("\\.");
        if (versionArr.length != 2)
        {
            Exception e = new IllegalSysArgumentException(String.format("Version=%s can only have one dot.", version));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
        return Integer.parseInt(versionArr[0]) * 1000 + Integer.parseInt(versionArr[1]);
    }

    public void redisIncrTest(String key)
    {
        redisService.del(key);
        if (redisService.incr(key) != 1) {
            logOrThrow("redisIncrTest fail on incr!");
        }
        checkIfEqual(key, 1, "redisIncrTest fail on incr!");
        if (redisService.incr(key) != 2) {
            logOrThrow("redisIncrTest fail on incr * 2!");
        }
        checkIfEqual(key, 2, "redisIncrTest fail on incr * 2!");

        redisService.del(key);
        int delta = 5, delta2 = -20;
        if (redisService.incrBy(key, delta) != delta) {
            logOrThrow("redisIncrTest fail on incrby %s!", delta);
        }
        checkIfEqual(key, delta, "redisIncrTest fail on incrby " + delta);
        if (redisService.incrBy(key, delta2) != (delta += delta2)) {
            logOrThrow("redisIncrTest fail on incrby negative int %s!", delta2);
        }
        checkIfEqual(key, delta, "redisIncrTest fail incrby negative int " + delta2 + "!");

        redisService.del(key);
        double floatDelta = 3.14, floatDelta2 = -28.14;
        if (redisService.incrByFloat(key, floatDelta) != floatDelta) {
            logOrThrow("redisIncrTest fail on incrbyfloat %s!", floatDelta);
        }
        checkIfEqual(key, floatDelta, "redisIncrTest fail on incrbyfloat!");
        if (redisService.incrByFloat(key, floatDelta2) != (floatDelta += floatDelta2)) {
            logOrThrow("redisIncrTest fail on incr by negative float %s!", floatDelta2);
        }
        checkIfEqual(key, floatDelta, "redisIncrTest fail on incr by negative float!");
    }

    private <V extends Number> void checkZhlchIncrexValueType(ZhlchIncrexValue<V> zhlchIncrexValue, Class<V> vCls,
                                                              String errorMsg)
    {
        if (!vCls.isInstance(zhlchIncrexValue.getValue()) || !vCls.isInstance(zhlchIncrexValue.getIncrement())
                || !vCls.isInstance(zhlchIncrexValue.getDelta())
                || (zhlchIncrexValue.getLbound() != null && !vCls.isInstance(zhlchIncrexValue.getLbound()))
                || (zhlchIncrexValue.getUbound() != null && !vCls.isInstance(zhlchIncrexValue.getUbound())))
        {
            logOrThrow("%s! fail on the type check of ZhlchIncrexValue", errorMsg);
        }
    }

    private <V extends Number> boolean isDeltaMinusIncrementWrong(
            Class<V> vCls, ZhlchIncrexValue<V> zhlchIncrexValue, V delta, V increment)
    {
        if (vCls == Integer.class) {
            return (Integer) zhlchIncrexValue.deltaMinusIncrement() != (Integer) delta - (Integer) increment;
        } else if (vCls == Long.class) {
            return (Long) zhlchIncrexValue.deltaMinusIncrement() != (Long) delta - (Long) increment;
        } else if (vCls == Double.class) {
            return isNotEqual((Double) zhlchIncrexValue.deltaMinusIncrement(), (Double) delta - (Double) increment);
        } else if (vCls == Float.class) {
            return isNotEqual((Float) zhlchIncrexValue.deltaMinusIncrement(), (Float) delta - (Float) increment);
        } else {
            Exception e = new IllegalSysArgumentException(String.format(
                    "vCls=%s must be int, long, double or float!", vCls.toGenericString()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    private <V extends Number> void checkZhlchIncrexValue(String key, ZhlchIncrexValue<V> zhlchIncrexValue, Class<V> vCls,
                                                          V value, V delta, String errorMsg)
    {
        checkZhlchIncrexValue(key, zhlchIncrexValue, vCls, value, delta, delta, errorMsg,
                false, false, false, false, false, value);
    }

    private <V extends Number> void checkZhlchIncrexValue(
            String key, ZhlchIncrexValue<V> zhlchIncrexValue, Class<V> vCls, V value, V increment, V delta,
            String errorMsg, boolean hasLbound, boolean hasUbound, boolean isReachingLbound, boolean isReachingUbound,
            boolean isThisTimeSaturate, V newValue)
    {
        checkZhlchIncrexValueType(zhlchIncrexValue, vCls, errorMsg);

        if (!(zhlchIncrexValue.getValue()).equals(value) || isNotGenericEqual(zhlchIncrexValue.getIncrement(), increment)
                || isNotGenericEqual(zhlchIncrexValue.getDelta(), delta)
                || zhlchIncrexValue.getLbound() == null == hasLbound || zhlchIncrexValue.getUbound() == null == hasUbound) {
            logOrThrow("%s field!", errorMsg);
        }
        if (zhlchIncrexValue.isReachingLbound() != isReachingLbound || zhlchIncrexValue.isReachingUbound() != isReachingUbound
                || zhlchIncrexValue.isReachingBound() != (isReachingLbound || isReachingUbound)
                || isDeltaMinusIncrementWrong(vCls, zhlchIncrexValue, delta, increment)
                || zhlchIncrexValue.isThisTimeSaturate() != isThisTimeSaturate) {
            logOrThrow("%s method!", errorMsg);
        }
        checkIfEqual(key, newValue, errorMsg + "!");
    }

    private <V extends Number> void incrExAndCheck(
            String key, V delta, V delta2, BiFunction<String, V, ZhlchIncrexValue<V>> incrExFunc, Class<V> vCls,
            String errorMsg)
    {
        redisService.del(key);
        ZhlchIncrexValue<V> zhlchIncrexValue = incrExFunc.apply(key, delta);
        checkZhlchIncrexValue(key, zhlchIncrexValue, vCls, delta, delta, errorMsg + " " + delta);

        if (delta2 != null) {
            zhlchIncrexValue = incrExFunc.apply(key, delta2);
            checkZhlchIncrexValue(key, zhlchIncrexValue, vCls, genericNumPlus(delta, delta2),
                    delta2, errorMsg + " (negative) " + delta2);
        }
    }

    @Deprecated
    public void redisIncrExTest(String key)
    {
        redisService.del(key);
        ZhlchIncrexValue<Integer> intZhlchIncrexValue = redisService.incrEx(key);
        String errorMsg = "redisIncrExTest fail on increx byint 1";
        checkZhlchIncrexValue(key, intZhlchIncrexValue, Integer.class, 1, 1, errorMsg);

        intZhlchIncrexValue = redisService.incrEx(key);
        errorMsg = "redisIncrExTest fail on increx byint 1 * 2";
        checkZhlchIncrexValue(key, intZhlchIncrexValue, Integer.class, 2, 1, errorMsg);

        redisService.del(key);
        ZhlchIncrexValue<Long> longZhlchIncrexValue = redisService.incrExByLong(key);
        errorMsg = "redisIncrExTest fail on increx by long 1";
        checkZhlchIncrexValue(key, longZhlchIncrexValue, Long.class, 1L, 1L, errorMsg);

        longZhlchIncrexValue = redisService.incrExByLong(key);
        errorMsg = "redisIncrExTest fail on increx by long 1 * 2";
        checkZhlchIncrexValue(key, longZhlchIncrexValue, Long.class, 2L, 1L, errorMsg);

        incrExAndCheck(key, 5, -20, redisService::incrEx,
                Integer.class, "redisIncrExTest fail on increx byint");
        incrExAndCheck(key, 5L, -20L, redisService::incrExByLong,
                Long.class, "redisIncrExTest fail on increx by long");
        incrExAndCheck(key, 3.14, -28.14, redisService::incrExByDouble,
                Double.class, "redisIncrExTest fail on increx by double");
        incrExAndCheck(key, 3.14f, -28.14f, redisService::incrExByFloat,
                Float.class, "redisIncrExTest fail on increx byfloat");

        // 错误参数测试，是否能被 .always() 清除
        BiFunction<String, Integer, ZhlchIncrexValue<Integer>> incrExFunc = (k, delta) ->
                redisService.incrEx(k, zhlchIncrExSpec -> zhlchIncrExSpec
                        .expiration(Expiration.keepTtl(), true).bounds(1, -1, true).always().incrBy(delta));
        BiFunction<String, Long, ZhlchIncrexValue<Long>> incrExByLongFunc = (k, delta) ->
                redisService.incrExByLong(k, zhlchIncrExSpec -> zhlchIncrExSpec
                        .expiration(Expiration.keepTtl(), true).bounds(1L, -1L, true).always().incrBy(delta));
        BiFunction<String, Double, ZhlchIncrexValue<Double>> incrExByDoubleFunc = (k, delta) ->
                redisService.incrExByDouble(k, zhlchIncrExSpec -> zhlchIncrExSpec
                        .expiration(Expiration.keepTtl(), true).bounds(1d, -1d, true).always().incrBy(delta));
        BiFunction<String, Float, ZhlchIncrexValue<Float>> incrExByFloatFunc = (k, delta) ->
                redisService.incrExByFloat(k, zhlchIncrExSpec -> zhlchIncrExSpec
                        .expiration(Expiration.keepTtl(), true).bounds(1f, -1f, true).always().incrBy(delta));

        incrExAndCheck(key, 10, null, incrExFunc, Integer.class,
                "redisIncrExTest fail on increx.always() byint");
        incrExAndCheck(key, 10L, null, incrExByLongFunc, Long.class,
                "redisIncrExTest fail on increx.always() by long");
        incrExAndCheck(key, 10d, null, incrExByDoubleFunc, Double.class,
                "redisIncrExTest fail on increx.always() by double");
        incrExAndCheck(key, 10f, null, incrExByFloatFunc, Float.class,
                "redisIncrExTest fail on increx.always() byfloat");
    }

    private <V extends Number> V genericNumMinus(Class<V> vCls, V a, V b)
    {
        if (vCls == Integer.class) {
            return vCls.cast((Integer) a - (Integer) b);
        } else if (vCls == Long.class) {
            return vCls.cast((Long) a - (Long) b);
        } else if (vCls == Double.class) {
            return vCls.cast((Double) a - (Double) b);
        } else if (vCls == Float.class) {
            return vCls.cast((Float) a - (Float) b);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "vCls=%s must be int, long, double or float!", vCls.getSimpleName()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    @Data
    @Accessors(chain = true)
    private static class IncrExArgs<V extends Number>
    {
        private V delta;
        private V lbound;
        private V ubound;
        private boolean saturate;
        private Expiration expiration;
        private boolean enx;

        public IncrExArgs(V delta, V lbound, V ubound, boolean saturate, Expiration expiration, boolean enx)
        {
            this.delta = delta;
            this.lbound = lbound;
            this.ubound = ubound;
            this.saturate = saturate;
            this.expiration = expiration;
            this.enx = enx;
        }
    }

    private <V extends Number> void incrEx_boundsAndCheck(
            String key, V delta, V oldValue, BiFunction<String, IncrExArgs<V>, ZhlchIncrexValue<V>> incrExFunc,
            boolean isDel, Class<V> vCls, V lbound, V ubound, boolean saturate, String errorMsg, boolean isNewValueNull)
    {
        incrEx_boundsAndCheck(key, delta, oldValue, incrExFunc, isDel, vCls, lbound, ubound, saturate,
                null, false, errorMsg, isNewValueNull);
    }

    private <V extends Number> void incrEx_boundsAndCheck(
            String key, V delta, V oldValue, BiFunction<String, IncrExArgs<V>, ZhlchIncrexValue<V>> incrExFunc,
            boolean isDel, Class<V> vCls, V lbound, V ubound, boolean saturate, Expiration expiration, boolean enx,
            String errorMsg, boolean isNewValueNull)
    {
        incrEx_boundsAndCheck(key, delta, oldValue, incrExFunc, isDel, vCls, lbound, ubound, saturate, expiration, enx,
                errorMsg, isNewValueNull, null);
    }

    private <V extends Number> void incrEx_boundsAndCheck(
            String key, V delta, V oldValue, BiFunction<String, IncrExArgs<V>, ZhlchIncrexValue<V>> incrExFunc,
            boolean isDel, Class<V> vCls, V lbound, V ubound, boolean saturate, Expiration expiration, boolean enx,
            String errorMsg, boolean isNewValueNull, Expiration checkExpiration)
    {
        if (isDel) {
            redisService.del(key);
        }
        ZhlchIncrexValue<V> zhlchIncrexValue = incrExFunc.apply(key,
                new IncrExArgs<>(delta, lbound, ubound, saturate, expiration, enx));

        V value = genericNumPlus(oldValue, delta);
        boolean isReachingLbound = false, isReachingUbound = false;
        boolean hasLbound = lbound != null, hasUbound = ubound != null, isThisTimeSaturate;
        if (hasLbound) {
            errorMsg += " lbound " + lbound;
            isReachingLbound = isGenericAMoreThanOrEqualToB(lbound, value, false);
        }
        if (hasUbound) {
            errorMsg += " ubound " + ubound;
            isReachingUbound = isGenericAMoreThanOrEqualToB(value, ubound, false);
        }
        if (saturate) {
            errorMsg += " saturate";
        }

        if (hasLbound && !isGenericAMoreThanOrEqualToB(value, lbound, false)) {
            value = saturate ? lbound : oldValue;
            isThisTimeSaturate = saturate && isNotGenericEqual(oldValue, lbound);
        } else if (hasUbound && !isGenericAMoreThanOrEqualToB(ubound, value, false)) {
            value = saturate ? ubound : oldValue;
            isThisTimeSaturate = saturate && isNotGenericEqual(oldValue, ubound);
        } else {
            isThisTimeSaturate = false;
        }
        V increment = genericNumMinus(vCls, value, oldValue);
        if (isNewValueNull) {
            requireTrueLegalArgument(isGenericEqual(value, 0), () -> "When the command is increx, " +
                    "only under the situation that key does not exist, the newValue in Redis will be null. " +
                    "Now, the return value is 0." +
                    "在 increx 中，只有 key 不存在时，Redis 中的 newValue 实际值才可能为 null! 此时返回值 value 为 0");
        }

        if (expiration != null) {
            errorMsg += " ";
            if (expiration.isPersistent()) {
                errorMsg += "persist";
            } else {
                if (isPrecise(expiration)) {
                    if (expiration.isUnixTimestamp()) {
                        errorMsg += "pxat";
                    } else {
                        errorMsg += "px";
                    }
                    errorMsg += " " + expiration.getExpirationTimeInMilliseconds();
                } else {
                    if (expiration.isUnixTimestamp()) {
                        errorMsg += "exat";
                    } else {
                        errorMsg += "ex";
                    }
                    errorMsg += " " + expiration.getExpirationTimeInSeconds();
                }
                if (enx) {
                    errorMsg += " enx";
                }
            }
        }
        checkZhlchIncrexValue(key, zhlchIncrexValue, vCls, value, increment, delta, errorMsg, hasLbound, hasUbound,
                isReachingLbound, isReachingUbound, isThisTimeSaturate, isNewValueNull ? null : value);

        if (checkExpiration != null) {
            if (isPrecise(checkExpiration)) {
                if (checkExpiration.isUnixTimestamp()) {
                    checkExpireTimeIfEqual(key, checkExpiration.getExpirationTimeInMilliseconds(),
                            TimeUnit.MILLISECONDS, errorMsg);
                } else {
                    checkPttlIfEqual(key, checkExpiration.getExpirationTimeInMilliseconds(), errorMsg);
                }
            } else {
                if (checkExpiration.isUnixTimestamp()) {
                    checkExpireTimeIfEqual(key, checkExpiration.getExpirationTime(), TimeUnit.SECONDS, errorMsg);
                } else {
                    checkTtlIfEqual(key, checkExpiration.getExpirationTime(), checkExpiration.getTimeUnit(), errorMsg);
                }
            }
        }
    }

    @Deprecated
    public void redisIncrEx_boundsTest(String key)
    {
        redisIncrEx_boundsTest(key, false);  // 48-write-command 40-read-command
        redisIncrEx_boundsTest(key, true);  // 40-write-command 32-read-command
    }

    @Deprecated
    private void redisIncrEx_boundsTest(String key, boolean saturate)
    {
        BiFunction<String, IncrExArgs<Integer>, ZhlchIncrexValue<Integer>> incrExFunc = (k, args)
                -> redisService.incrEx(k, args.delta, args.lbound, args.ubound, args.saturate);
        BiFunction<String, IncrExArgs<Long>, ZhlchIncrexValue<Long>> incrExByLongFunc = (k, args)
                -> redisService.incrExByLong(k, args.delta, args.lbound, args.ubound, args.saturate);
        BiFunction<String, IncrExArgs<Double>, ZhlchIncrexValue<Double>> incrExByDoubleFunc = (k, args)
                -> redisService.incrExByDouble(k, args.delta, args.lbound, args.ubound, args.saturate);
        BiFunction<String, IncrExArgs<Float>, ZhlchIncrexValue<Float>> incrExByFloatFunc = (k, args)
                -> redisService.incrExByFloat(k, args.delta, args.lbound, args.ubound, args.saturate);

        redisService.del(key);
        String errorMsg = "redisIncrEx_boundsTest fail on increx by";

        if (!saturate) {
            incrEx_boundsAndCheck(key, 15, 0, incrExFunc, false, Integer.class,
                    null, 10, false, errorMsg + "int 15 from 0", true);
            incrEx_boundsAndCheck(key, -15, 0, incrExFunc, false, Integer.class,
                    10, null, false, errorMsg + "int -15 from 0", true);

            incrEx_boundsAndCheck(key, 15L, 0L, incrExByLongFunc, false, Long.class,
                    null, 10L, false, errorMsg + " long 15 from 0", true);
            incrEx_boundsAndCheck(key, -15L, 0L, incrExByLongFunc, false, Long.class,
                    10L, null, false, errorMsg + " long -15 from 0", true);

            incrEx_boundsAndCheck(key, 1.5, 0d, incrExByDoubleFunc, false, Double.class,
                    null, 1d, false, errorMsg + " double 1.5 from 0", true);
            incrEx_boundsAndCheck(key, -1.5, 0d, incrExByDoubleFunc, false, Double.class,
                    -1d, null, false, errorMsg + " double -1.5 from 0", true);

            incrEx_boundsAndCheck(key, 1.5f, 0f, incrExByFloatFunc, false, Float.class,
                    null, 1f, false, errorMsg + "float 1.5 from 0", true);
            incrEx_boundsAndCheck(key, -1.5f, 0f, incrExByFloatFunc, false, Float.class,
                    -1f, null, false, errorMsg + "float -1.5 from 0", true);
        }

        incrEx_boundsAndCheck(key, 15, 0, incrExFunc, false, Integer.class,
                10, 20, saturate, errorMsg + "int 15 from 0", false);
        incrEx_boundsAndCheck(key, 2, 15, incrExFunc, false, Integer.class,
                10, 20, saturate, errorMsg + "int 2 from 15", false);
        incrEx_boundsAndCheck(key, 15, 17, incrExFunc, false, Integer.class,
                10, 20, saturate, errorMsg + "int 15 from 17", false);
        incrEx_boundsAndCheck(key, 3, saturate ? 20 : 17, incrExFunc, false, Integer.class,
                10, 20, saturate, errorMsg + "int 3 from ?", false);
        incrEx_boundsAndCheck(key, -15, 0, incrExFunc, true, Integer.class,
                -20, -10, saturate, errorMsg + "int -15 from 0", false);
        incrEx_boundsAndCheck(key, -2, -15, incrExFunc, false, Integer.class,
                -20, -10, saturate, errorMsg + "int -2 from -15", false);
        incrEx_boundsAndCheck(key, -15, -17, incrExFunc, false, Integer.class,
                -20, -10, saturate, errorMsg + "int -15 from -17", false);
        incrEx_boundsAndCheck(key, -3, saturate ? -20 : -17, incrExFunc, false, Integer.class,
                -20, -10, saturate, errorMsg + "int -3 from ?", false);

        incrEx_boundsAndCheck(key, 15L, 0L, incrExByLongFunc, true, Long.class,
                10L, 20L, saturate, errorMsg + " long 15 from 0", false);
        incrEx_boundsAndCheck(key, 2L, 15L, incrExByLongFunc, false, Long.class,
                10L, 20L, saturate, errorMsg + " long 2 from 15", false);
        incrEx_boundsAndCheck(key, 15L, 17L, incrExByLongFunc, false, Long.class,
                10L, 20L, saturate, errorMsg + " long 15 from 17", false);
        incrEx_boundsAndCheck(key, 3L, saturate ? 20L : 17L, incrExByLongFunc, false, Long.class,
                10L, 20L, saturate, errorMsg + " long 3 from ?", false);
        incrEx_boundsAndCheck(key, -15L, 0L, incrExByLongFunc, true, Long.class,
                -20L, -10L, saturate, errorMsg + " long -15 from 0", false);
        incrEx_boundsAndCheck(key, -2L, -15L, incrExByLongFunc, false, Long.class,
                -20L, -10L, saturate, errorMsg + " long -2 from -15", false);
        incrEx_boundsAndCheck(key, -15L, -17L, incrExByLongFunc, false, Long.class,
                -20L, -10L, saturate, errorMsg + " long -15 from -17", false);
        incrEx_boundsAndCheck(key, -3L, saturate ? -20L : -17L, incrExByLongFunc, false, Long.class,
                -20L, -10L, saturate, errorMsg + " long -3 from ?", false);

        incrEx_boundsAndCheck(key, 1.5, 0d, incrExByDoubleFunc, true, Double.class,
                1d, 2d, saturate, errorMsg + " double 1.5 from 0", false);
        incrEx_boundsAndCheck(key, 0.2, 1.5, incrExByDoubleFunc, false, Double.class,
                1d, 2d, saturate, errorMsg + " double 0.2 from 1.5", false);
        incrEx_boundsAndCheck(key, 1.5, 1.7, incrExByDoubleFunc, false, Double.class,
                1d, 2d, saturate, errorMsg + " double 1.5 from 1.7", false);
        incrEx_boundsAndCheck(key, 0.3, saturate ? 2d : 1.7, incrExByDoubleFunc, false, Double.class,
                1d, 2d, saturate, errorMsg + " double 0.3 from ?", false);
        incrEx_boundsAndCheck(key, -1.5, 0d, incrExByDoubleFunc, true, Double.class,
                -2d, -1d, saturate, errorMsg + " double -1.5 from 0", false);
        incrEx_boundsAndCheck(key, -0.2, -1.5, incrExByDoubleFunc, false, Double.class,
                -2d, -1d, saturate, errorMsg + " double -0.2 from -1.5", false);
        incrEx_boundsAndCheck(key, -1.5, -1.7, incrExByDoubleFunc, false, Double.class,
                -2d, -1d, saturate, errorMsg + " double -1.5 from -1.7", false);
        incrEx_boundsAndCheck(key, -0.3, saturate ? -2d : -1.7, incrExByDoubleFunc, false, Double.class,
                -2d, -1d, saturate, errorMsg + " double -0.3 from ?", false);

        incrEx_boundsAndCheck(key, 1.5f, 0f, incrExByFloatFunc, true, Float.class,
                1f, 2f, saturate, errorMsg + "float 1.5 from 0", false);
        incrEx_boundsAndCheck(key, 0.2f, 1.5f, incrExByFloatFunc,false,  Float.class,
                1f, 2f, saturate, errorMsg + "float 0.2 from 1.5", false);
        incrEx_boundsAndCheck(key, 1.5f, 1.7f, incrExByFloatFunc,false,  Float.class,
                1f, 2f, saturate, errorMsg + "float 1.5 from 1.7", false);
        incrEx_boundsAndCheck(key, 0.3f, saturate ? 2f : 1.7f, incrExByFloatFunc,false,  Float.class,
                1f, 2f, saturate, errorMsg + "float 0.3 from ?", false);
        incrEx_boundsAndCheck(key, -1.5f, 0f, incrExByFloatFunc, true, Float.class,
                -2f, -1f, saturate, errorMsg + "float -1.5 from 0", false);
        incrEx_boundsAndCheck(key, -0.2f, -1.5f, incrExByFloatFunc,false,  Float.class,
                -2f, -1f, saturate, errorMsg + "float -0.2 from -1.5", false);
        incrEx_boundsAndCheck(key, -1.5f, -1.7f, incrExByFloatFunc,false,  Float.class,
                -2f, -1f, saturate, errorMsg + "float -1.5 from -1.7", false);
        incrEx_boundsAndCheck(key, -0.3f, saturate ? -2f : -1.7f, incrExByFloatFunc,false,  Float.class,
                -2f, -1f, saturate, errorMsg + "float -0.3 from ?", false);
    }

    @Deprecated
    public void redisIncrEx_exTest(String key)
    {
        long timeout = 10, pTimeout = timeout * 1000, timeout2 = 20, pTimeout2 = timeout * 1000;
        incrEx_saturateAndCheck(key, Expiration.from(timeout, TimeUnit.SECONDS),
                Expiration.from(timeout2, TimeUnit.SECONDS));  // 48-write-command 72-read-command
        incrEx_saturateAndCheck(key, Expiration.from(pTimeout, TimeUnit.MILLISECONDS),
                Expiration.from(pTimeout2, TimeUnit.MILLISECONDS));

        incrEx_saturateAndCheck(key, Expiration.unixTimestamp(timeoutToExpireTime(timeout, 1000), TimeUnit.SECONDS),
                Expiration.unixTimestamp(timeoutToExpireTime(timeout2, 1000), TimeUnit.SECONDS));
        incrEx_saturateAndCheck(key, Expiration.unixTimestamp(pTimeout + TimeUtil.getTimestamp(), TimeUnit.MILLISECONDS),
                Expiration.unixTimestamp(pTimeout2 + TimeUtil.getTimestamp(), TimeUnit.MILLISECONDS));
    }

    @Deprecated
    public void incrEx_saturateAndCheck(String key, Expiration expiration, Expiration expiration2)
    {
        incrEx_exAndCheck(key, false, expiration, expiration2);  // 28-write-command 40-read-command
        incrEx_exAndCheck(key, true, expiration, expiration2);  // 20-write-command 32-read-command
    }

    @Deprecated
    private void incrEx_exAndCheck(String key, boolean saturate, Expiration expiration, Expiration expiration2)
    {
        BiFunction<String, IncrExArgs<Integer>, ZhlchIncrexValue<Integer>> incrExFunc = (k, args) ->
                redisService.incrEx(k, args.delta, args.lbound, args.ubound, args.saturate, args.expiration, args.enx);
        BiFunction<String, IncrExArgs<Long>, ZhlchIncrexValue<Long>> incrExByLongFunc = (k, args) ->
                redisService.incrExByLong(k, args.delta, args.lbound, args.ubound, args.saturate, args.expiration, args.enx);
        BiFunction<String, IncrExArgs<Double>, ZhlchIncrexValue<Double>> incrExByDoubleFunc = (k, args) ->
                redisService.incrExByDouble(k, args.delta, args.lbound, args.ubound, args.saturate, args.expiration, args.enx);
        BiFunction<String, IncrExArgs<Float>, ZhlchIncrexValue<Float>> incrExByFloatFunc = (k, args) ->
                redisService.incrExByFloat(k, args.delta, args.lbound, args.ubound, args.saturate, args.expiration, args.enx);

        // BiFunction<String, IncrExArgs<Integer>, ZhlchIncrexValue<Integer>> incrExFunc = (k, args) ->
        //         redisService.incrEx(k, zhlchIncrExSpec -> zhlchIncrExSpec.always().incrBy(args.delta)
        //                 .expiration(args.expiration, args.enx).bounds(args.lbound, args.ubound, args.saturate));
        // BiFunction<String, IncrExArgs<Long>, ZhlchIncrexValue<Long>> incrExByLongFunc = (k, args) ->
        //         redisService.incrExByLong(k, zhlchIncrExSpec -> zhlchIncrExSpec.always().incrBy(args.delta)
        //                 .expiration(args.expiration, args.enx).bounds(args.lbound, args.ubound, args.saturate));
        // BiFunction<String, IncrExArgs<Double>, ZhlchIncrexValue<Double>> incrExByDoubleFunc = (k, args) ->
        //         redisService.incrExByDouble(k, zhlchIncrExSpec -> zhlchIncrExSpec.always().incrBy(args.delta)
        //                 .expiration(args.expiration, args.enx).bounds(args.lbound, args.ubound, args.saturate));
        // BiFunction<String, IncrExArgs<Float>, ZhlchIncrexValue<Float>> incrExByFloatFunc = (k, args) ->
        //         redisService.incrExByFloat(k, zhlchIncrExSpec -> zhlchIncrExSpec.always().incrBy(args.delta)
        //                 .expiration(args.expiration, args.enx).bounds(args.lbound, args.ubound, args.saturate));

        redisService.del(key);
        Expiration saturateEx = saturate ? expiration : expiration2;
        Expiration desaturateEx = saturate ? expiration2 : expiration;
        String errorMsg = "redisIncrEx_exTest fail on increx by";

        if (!saturate) {
            incrEx_outOfBoundAndCheck(key, expiration, false, errorMsg,
                    incrExFunc, incrExByLongFunc, incrExByDoubleFunc, incrExByFloatFunc);
        }

        incrEx_boundsAndCheck(key, 15, 0, incrExFunc, false, Integer.class, 10, 20,
                saturate, expiration, false, errorMsg + "int 15 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 2, 15, incrExFunc, false, Integer.class, 10, 20,
                saturate, expiration2, false, errorMsg + "int 2 from 15", false, expiration2);
        incrEx_boundsAndCheck(key, 15, 17, incrExFunc, false, Integer.class, 10, 20,
                saturate, expiration, false, errorMsg + "int 15 from 17", false, saturateEx);
        incrEx_boundsAndCheck(key, 3, saturate ? 20 : 17, incrExFunc, false, Integer.class, 10, 20,
                saturate, desaturateEx, false, errorMsg + "int 3 from ?", false, desaturateEx);

        incrEx_boundsAndCheck(key, 15L, 0L, incrExByLongFunc, true, Long.class, 10L, 20L,
                saturate, expiration, false, errorMsg + " long 15 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 2L, 15L, incrExByLongFunc, false, Long.class, 10L, 20L,
                saturate, expiration2, false, errorMsg + " long 2 from 15", false, expiration2);
        incrEx_boundsAndCheck(key, 15L, 17L, incrExByLongFunc, false, Long.class, 10L, 20L,
                saturate, expiration, false, errorMsg + " long 15 from 17", false, saturateEx);
        incrEx_boundsAndCheck(key, 3L, saturate ? 20L : 17L, incrExByLongFunc, false, Long.class, 10L, 20L,
                saturate, desaturateEx, false, errorMsg + " long 3 from ?", false, desaturateEx);

        incrEx_boundsAndCheck(key, 1.5, 0d, incrExByDoubleFunc, true, Double.class, 1d, 2d,
                saturate, expiration, false, errorMsg + " double 1.5 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 0.2, 1.5, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                saturate, expiration2, false, errorMsg + " double 0.2 from 1.5", false, expiration2);
        incrEx_boundsAndCheck(key, 1.5, 1.7, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                saturate, expiration, false, errorMsg + " double 1.5 from 1.7", false, saturateEx);
        incrEx_boundsAndCheck(key, 0.3, saturate ? 2d : 1.7, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                saturate, desaturateEx, false, errorMsg + " double 0.3 from ?", false, desaturateEx);

        incrEx_boundsAndCheck(key, 1.5f, 0f, incrExByFloatFunc, true, Float.class, 1f, 2f,
                saturate, expiration, false, errorMsg + "float 1.5 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 0.2f, 1.5f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                saturate, expiration2, false, errorMsg + "float 0.2 from 1.5", false, expiration2);
        incrEx_boundsAndCheck(key, 1.5f, 1.7f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                saturate, expiration, false, errorMsg + "float 1.5 from 1.7", false, saturateEx);
        incrEx_boundsAndCheck(key, 0.3f, saturate ? 2f : 1.7f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                saturate, desaturateEx, false, errorMsg + "float 0.3 from ?", false, desaturateEx);
    }

    private void incrEx_outOfBoundAndCheck(
            String key, Expiration expiration, boolean enx, String errorMsg,
            BiFunction<String, IncrExArgs<Integer>, ZhlchIncrexValue<Integer>> incrExFunc,
            BiFunction<String, IncrExArgs<Long>, ZhlchIncrexValue<Long>> incrExByLongFunc,
            BiFunction<String, IncrExArgs<Double>, ZhlchIncrexValue<Double>> incrExByDoubleFunc,
            BiFunction<String, IncrExArgs<Float>, ZhlchIncrexValue<Float>> incrExByFloatFunc)
    {
        incrEx_boundsAndCheck(key, 15, 0, incrExFunc, false, Integer.class, null, 10,
                false, expiration, enx, errorMsg + "int 15 from 0", true);
        incrEx_boundsAndCheck(key, -15, 0, incrExFunc, false, Integer.class, -10, null,
                false, expiration, enx, errorMsg + "int -15 from 0", true);

        incrEx_boundsAndCheck(key, 15L, 0L, incrExByLongFunc, false, Long.class, null, 10L,
                false, expiration, enx, errorMsg + "int 15 from 0", true);
        incrEx_boundsAndCheck(key, -15L, 0L, incrExByLongFunc, false, Long.class, -10L, null,
                false, expiration, enx, errorMsg + "int -15 from 0", true);

        incrEx_boundsAndCheck(key, 1.5, 0d, incrExByDoubleFunc, false, Double.class, null, 1d,
                false, expiration, enx, errorMsg + " double 1.5 from 0", true);
        incrEx_boundsAndCheck(key, -1.5, 0d, incrExByDoubleFunc, false, Double.class, -1d, null,
                false, expiration, enx, errorMsg + " double -1.5 from 0", true);

        incrEx_boundsAndCheck(key, 1.5f, 0f, incrExByFloatFunc, false, Float.class, null, 1f,
                false, expiration, enx, errorMsg + " double 1.5 from 0", true);
        incrEx_boundsAndCheck(key, -1.5f, 0f, incrExByFloatFunc, false, Float.class, -1f, null,
                false, expiration, enx, errorMsg + " double -1.5 from 0", true);
    }

    @Deprecated
    public void redisIncrEx_enxTest(String key)  // Include IncrEx_persistTest
    {
        long timeout = 10, pTimeout = timeout * 1000;
        incrEx_enxAndCheck(key, Expiration.from(timeout, TimeUnit.SECONDS));  // 28-write-command 40-read-command
        incrEx_enxAndCheck(key, Expiration.from(pTimeout, TimeUnit.MILLISECONDS));
        incrEx_enxAndCheck(key, Expiration.persistent());
    }

    @Deprecated
    private void incrEx_enxAndCheck(String key, Expiration expiration)  // 其中包含 IncrEx_persistTest
    {
        BiFunction<String, IncrExArgs<Integer>, ZhlchIncrexValue<Integer>> incrExFunc = (k, args) ->
                redisService.incrEx(k, zhlchIncrExSpec -> {
                    zhlchIncrExSpec.incrBy(args.delta).persist().expiration(args.expiration, args.enx)
                            .bounds(args.lbound, args.ubound, args.saturate);
                    if (args.expiration.isPersistent()) {
                        zhlchIncrExSpec.expiration(expiration, args.enx).persist().incrBy(args.delta);
                    }
                });
        BiFunction<String, IncrExArgs<Long>, ZhlchIncrexValue<Long>> incrExByLongFunc = (k, args) ->
                redisService.incrExByLong(k, zhlchIncrExSpec -> {
                    zhlchIncrExSpec.incrBy(args.delta).persist().expiration(args.expiration, args.enx)
                            .bounds(args.lbound, args.ubound, args.saturate);
                    if (args.expiration.isPersistent()) {
                        zhlchIncrExSpec.expiration(expiration, args.enx).persist().incrBy(args.delta);
                    }
                });
        BiFunction<String, IncrExArgs<Double>, ZhlchIncrexValue<Double>> incrExByDoubleFunc = (k, args) ->
                redisService.incrExByDouble(k, zhlchIncrExSpec -> {
                    zhlchIncrExSpec.incrBy(args.delta).persist().expiration(args.expiration, args.enx)
                            .bounds(args.lbound, args.ubound, args.saturate);
                    if (args.expiration.isPersistent()) {
                        zhlchIncrExSpec.expiration(expiration, args.enx).persist().incrBy(args.delta);
                    }
                });
        BiFunction<String, IncrExArgs<Float>, ZhlchIncrexValue<Float>> incrExByFloatFunc = (k, args) ->
                redisService.incrExByFloat(k, zhlchIncrExSpec -> {
                    zhlchIncrExSpec.incrBy(args.delta).persist().expiration(args.expiration, args.enx)
                            .bounds(args.lbound, args.ubound, args.saturate);
                    if (args.expiration.isPersistent()) {
                        zhlchIncrExSpec.expiration(expiration, args.enx).persist().incrBy(args.delta);
                    }
                });

        redisService.del(key);
        boolean enx = !expiration.isPersistent();
        Expiration expiration2 = expiration.isPersistent() ? Expiration.persistent()
                // The value will not be set because of failed condition.
                // Therefore, the param, expirationTime, can be very small.
                // 参数 expirationTime 的值会因条件失败设置不上，所以多小都行
                : Expiration.from(1, TimeUnit.MILLISECONDS);
        Expiration expiration3 = expiration.isPersistent() ? Expiration.from(10, TimeUnit.SECONDS)
                : Expiration.persistent();
        String errorMsg = "redisIncrEx_enxTest fail on increx by";
        incrEx_outOfBoundAndCheck(key, expiration, enx, errorMsg, incrExFunc,
                incrExByLongFunc, incrExByDoubleFunc, incrExByFloatFunc);

        incrEx_boundsAndCheck(key, 15, 0, incrExFunc, false, Integer.class, 10, 20,
                false, expiration, enx, errorMsg + "int 15 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 2, 15, incrExFunc, false, Integer.class, 10, 20,
                false, expiration2, enx, errorMsg + "int 2 from 15", false, expiration);
        incrEx_boundsAndCheck(key, 15, 17, incrExFunc, false, Integer.class, 10, 20,
                false, expiration3, !enx, errorMsg + "int 15 from 17", false, expiration);
        incrEx_boundsAndCheck(key, 3, 17, incrExFunc, false, Integer.class, 10, 20,
                false, expiration3, !enx, errorMsg + "int 3 from 17", false, expiration3);

        incrEx_boundsAndCheck(key, 15L, 0L, incrExByLongFunc, true, Long.class, 10L, 20L,
                false, expiration, enx, errorMsg + " long 15 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 2L, 15L, incrExByLongFunc, false, Long.class, 10L, 20L,
                false, expiration2, enx, errorMsg + " long 2 from 15", false, expiration);
        incrEx_boundsAndCheck(key, 15L, 17L, incrExByLongFunc, false, Long.class, 10L, 20L,
                false, expiration3, !enx, errorMsg + " long 15 from 17", false, expiration);
        incrEx_boundsAndCheck(key, 3L, 17L, incrExByLongFunc, false, Long.class, 10L, 20L,
                false, expiration3, !enx, errorMsg + " long 3 from 17", false, expiration3);

        incrEx_boundsAndCheck(key, 1.5, 0d, incrExByDoubleFunc, true, Double.class, 1d, 2d,
                false, expiration, enx, errorMsg + " double 1.5 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 0.2, 1.5, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                false, expiration2, enx, errorMsg + " double 0.2 from 1.5", false, expiration);
        incrEx_boundsAndCheck(key, 1.5, 1.7, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                false, expiration3, !enx, errorMsg + " double 1.5 from 1.7", false, expiration);
        incrEx_boundsAndCheck(key, 0.3, 1.7, incrExByDoubleFunc, false, Double.class, 1d, 2d,
                false, expiration3, !enx, errorMsg + " double 0.3 from 1.7", false, expiration3);

        incrEx_boundsAndCheck(key, 1.5f, 0f, incrExByFloatFunc, true, Float.class, 1f, 2f,
                false, expiration, enx, errorMsg + "float 1.5 from 0", false, expiration);
        incrEx_boundsAndCheck(key, 0.2f, 1.5f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                false, expiration2, enx, errorMsg + "float 0.2 from 1.5", false, expiration);
        incrEx_boundsAndCheck(key, 1.5f, 1.7f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                false, expiration3, !enx, errorMsg + "float 1.5 from 1.7", false, expiration);
        incrEx_boundsAndCheck(key, 0.3f, 1.7f, incrExByFloatFunc, false, Float.class, 1f, 2f,
                false, expiration3, !enx, errorMsg + "float 0.3 from 1.7", false, expiration3);
    }


    public <T> void redisSetTest(String key, T value)
    {
        redisService.del(key);
        checkIfEqual(key, null, "redisGetExTest fail on del + get");

        redisService.set(key, value);
        checkIfEqual(key, value, "redisSetTest fail!");

        if (redisService.ttl(key) != -1) {
            logOrThrow("redisSetTest fail on ttl!");
        }
        // // null test：***** Cannot use RedisSerializer.string(). The following reasons: *****
        // // ***** Cannot use "return bytes == null ? null : ..." when deserialize(). *****
        // // ***** Must use "return bytes == null || bytes.length == 0 ? null : ..." when deserialize(). *****
        // // null 测试：***** 不能使用 RedisSerializer.string()，原因如下 *****
        // // ***** 不能使用 deserialize() 时的 return bytes == null ? null : ... *****
        // // ***** 需要使用 deserialize() 时的 return bytes == null || bytes.length == 0 ? null : ... *****
        // redisService.set(key, null);
        // checkIfEqual(key, null, "redisSetTest fail!");
        //
        // if (redisService.ttl(key) != -1) {
        //     logOrThrow("redisSetTest fail on ttl!");
        // }
    }

    @SuppressWarnings("unchecked")
    private <T> void checkIfEqual(String key, T value, String errorMsg)
    {
        T currentValue;
        if (value instanceof Double) {
            // When use the command, incr or increx, to add 2 floats to integer, the class type will become int.
            // Therefore, the received class type should be explicitly specified as double.
            // 若使用 incr/increx 命令将2个 float 相加后变为整数，类型会变为 int; 所以接收类型需显式指定为 double
            currentValue = (T) redisService.getDouble(key);
        } else {
            currentValue = redisService.get(key);
        }

        if (currentValue == null) {
            if (value != null) {
                logOrThrow("%s value=%s, currentValue=null", errorMsg, value);
            }
        }
        else {
            Object currentObj = objParseNum(currentValue);
            if (currentObj instanceof Number && value instanceof Number)
            {
                if (isInstanceOfDecimal((Number) currentObj) || isInstanceOfDecimal((Number) value))
                {
                    if (currentObj instanceof Double && value instanceof Double) {
                        if (isNotEqual((Double) currentObj, (Double) value)) {
                            logOrThrow("%s doubleValue=%s, doubleCurrentValue=%s", errorMsg, value, currentObj);
                        }
                    } else {
                        if (isNotGenericEqual((Number) currentObj, (Number) value)) {
                            logOrThrow("%s valueDecimal=%s, currentValueDecimal=%s", errorMsg, value, currentObj);
                        }
                    }
                }
                else if (((Number) currentObj).longValue() != ((Number) value).longValue()) {
                    logOrThrow("%s valueNum=%s, currentValueNum=%s", errorMsg, value, currentObj);
                }
            } else {
                if (!currentObj.equals(value)) {
                    logOrThrow("%s value=%s, currentValue=%s", errorMsg, value, currentObj);
                }
            }
        }
    }

    public <T> void redisSet_keepttlTest(String key, T value)
    {
        int timeout = 10;
        redisService.set(key, value, timeout);
        redisService.set_keepTtl(key, value);
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisKeepttlTest fail!");
    }

    /**
     * Check expiration time interval if equal. 检查过期时间间隔是否一致
     */
    private <T> void checkTtlIfEqual(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        checkTtlIfEqual(key, timeout, timeUnit, errorMsg);
        checkIfEqual(key, value, errorMsg);
    }

    /**
     * Check expiration time interval if equal. 检查过期时间间隔是否一致
     */
    private void checkTtlIfEqual(String key, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        long ttl;
        if ((ttl = redisService.ttl(key, timeUnit)) != timeout && ttl != timeout - 1) {  // Accept 1s delay. 有延迟所以可以减1
            logOrThrow("%s ttl=%s, timeout=%s", errorMsg, ttl, timeout);
        }
    }

    /**
     * Check expiration time interval if equal. 检查过期时间间隔是否一致
     */
    private <T> void checkPttlIfEqual(String key, T value, long pTimeout, String errorMsg)
    {
        checkPttlIfEqual(key, pTimeout, errorMsg);
        checkIfEqual(key, value, errorMsg);
    }

    /**
     * Check expiration time interval if equal. 检查过期时间间隔是否一致
     */
    private void checkPttlIfEqual(String key, long pTimeout, String errorMsg)
    {
        long pttl;
        if ((pttl = redisService.pttl(key)) > pTimeout || pttl < pTimeout - 100) {  // Accept 100ms delay. 允许延迟小于 100ms
            logOrThrow("%s pttl=%s, pTimeout=%s", errorMsg, pttl, pTimeout);
        }
    }

    /**
     * setex + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    private <T> void set_exAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.set(key, value, timeout, timeUnit);
        checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);
    }

    public <T> void redisSet_exTest(String key, T value)
    {
        long timeout = 10, pTimeout = timeout * 1000;

        redisService.set(key, value, timeout);
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisSetExTest fail on sec!");

        redisService.set_px(key, value, pTimeout);
        checkPttlIfEqual(key, value, pTimeout, "redisSetExTest fail on ms!");

        set_exAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisSetExTest fail on min!");
        set_exAndCheck(key, value, timeout, TimeUnit.HOURS, "redisSetExTest fail on hour!");
        set_exAndCheck(key, value, timeout, TimeUnit.DAYS, "redisSetExTest fail on day!");
    }

    /**
     * 检查过期时间是否一致
     */
    private <T> void checkExpireTimeIfEqual(String key, T value, long timestamp, TimeUnit timeUnit, String errorMsg)
    {
        checkExpireTimeIfEqual(key, timestamp, timeUnit, errorMsg);
        checkIfEqual(key, value, errorMsg);
    }

    /**
     * 检查过期时间是否一致
     */
    private void checkExpireTimeIfEqual(String key, long timestamp, TimeUnit timeUnit, String errorMsg)
    {
        long expireTime;  // Expire time has no delay. 过期时间不会有延迟误差
        if ((expireTime = redisService.expireTime(key, timeUnit)) != timestamp) {
            logOrThrow("%s expireTime=%s, timestamp=%s", errorMsg, expireTime, timestamp);
        }
    }

    /**
     * setexAt + check
     * @see checkExpireTimeIfEqual(String, T, long, TimeUnit, String)
     */
    private <T> void set_exAtAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg,
                                      long timestampDividedBy)
    {
        long timestamp = timeoutToExpireTime(timeout, timestampDividedBy);
        redisService.set_exAt(key, value, timestamp, timeUnit);
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit, errorMsg);
    }

    private long timeoutToExpireTime(long timeout, long timestampDividedBy)
    {
        return timeout + TimeUtil.getTimestamp() / timestampDividedBy;
    }

    public <T> void redisSet_exAtTest(String key, T value)
    {
        long timeout = 10, pTimeout = timeout * 1000, timestampDividedBy = 1000, timestamp, pexpireTime;

        redisService.set_exAt(key, value, (timestamp = timeoutToExpireTime(timeout, timestampDividedBy)));
        checkExpireTimeIfEqual(key, value, timestamp, TimeUnit.SECONDS, "redisSetExAtTest fail on sec!");

        redisService.set_pxAt(key, value, (timestamp = pTimeout + TimeUtil.getTimestamp()));
        if ((pexpireTime = redisService.pexpireTime(key)) != timestamp) {
            logOrThrow("redisSetExAtTest fail on ms! pexpireTime=%s, pTimestamp=%s", pexpireTime, timestamp);
        }
        checkIfEqual(key, value, "redisSetExAtTest fail on ms!");

        timestampDividedBy *= 60;
        set_exAtAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisSetExAtTest fail on min!", timestampDividedBy);

        timestampDividedBy *= 60;
        set_exAtAndCheck(key, value, timeout, TimeUnit.HOURS, "redisSetExAtTest fail on hour!", timestampDividedBy);

        timestampDividedBy *= 24;
        set_exAtAndCheck(key, value, timeout, TimeUnit.DAYS, "redisSetExAtTest fail on day!", timestampDividedBy);
    }


    public <T> void redisSet_nxTest(String key, T value, T value2)
    {
        redisService.del(key);
        if (!redisService.set_nx(key, value)) {
            logOrThrow("redisSet_nxTest fail on del + set_nx!");
        }
        checkIfEqual(key, value, "redisSet_nxTest fail on del + set_nx + get!");

        if (redisService.set_nx(key, value2)) {
            logOrThrow("redisSet_nxTest fail on set + set_nx!");
        }
        checkIfEqual(key, value, "redisSet_nxTest fail on set + set_nx + get!");
    }

    /**
     * setnx + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void set_nx_exAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.del(key);
        if (!redisService.set_nx(key, value, timeout, timeUnit)) {
            logOrThrow(errorMsg);
        }
        checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);

        errorMsg += "2";
        if (redisService.set_nx(key, value, timeout, timeUnit)) {
            logOrThrow(errorMsg);
        }
        checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);
    }

    public <T> void redisSet_nx_exTest(String key, T value)
    {
        long timeout = 10, pTimeout = timeout * 1000;

        redisService.del(key);
        if (!redisService.set_nx(key, value, timeout)) {
            logOrThrow("redisSet_nx_exTest fail on sec!");
        }
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisSet_nx_exTest fail on sec!");

        if (redisService.set_nx(key, value, timeout)) {
            logOrThrow("redisSet_nx_exTest fail on sec!");
        }
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisSet_nx_exTest fail on sec!");

        redisService.del(key);
        if (!redisService.set_nx_px(key, value, pTimeout)) {
            logOrThrow("redisSet_nx_exTest fail on ms!");
        }
        checkPttlIfEqual(key, value, pTimeout, "redisSet_nx_exTest fail on ms!");

        if (redisService.set_nx_px(key, value, pTimeout)) {
            logOrThrow("redisSet_nx_exTest fail on ms2!");
        }
        checkPttlIfEqual(key, value, pTimeout, "redisSet_nx_exTest fail on ms2!");

        set_nx_exAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisSet_nx_exTest fail on min!");
        set_nx_exAndCheck(key, value, timeout, TimeUnit.HOURS, "redisSet_nx_exTest fail on hour!");
        set_nx_exAndCheck(key, value, timeout, TimeUnit.DAYS, "redisSet_nx_exTest fail on day!");
    }

    public <T> void redisSet_xxTest(String key, T value, T value2)
    {
        redisService.del(key);
        if (redisService.set_xx(key, value)) {
            logOrThrow("redisSet_xxTest fail on del + set_xx!");
        }
        checkIfEqual(key, null, "redisSet_xxTest fail on del + set_xx + get!");

        redisService.set(key, value);
        if (!redisService.set_xx(key, value2)) {
            logOrThrow("redisSet_xxTest fail on set + set_xx!");
        }
        checkIfEqual(key, value2, "redisSet_xxTest fail on set + set_xx + get!");
    }

    /**
     * set_xx + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void set_xx_exAndCheck(String key, T value, T value2, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.del(key);
        if (redisService.set_xx(key, value, timeout, timeUnit)) {
            logOrThrow(errorMsg);
        }
        if (redisService.ttl(key) != -2) {
            logOrThrow("%s + ttl", errorMsg);
        }
        checkIfEqual(key, null, errorMsg);

        errorMsg += "2";
        redisService.set(key, value);
        if (!redisService.set_xx(key, value2, timeout, timeUnit)) {
            logOrThrow(errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg);
    }

    public <T> void redisSet_xx_exTest(String key, T value, T value2)
    {
        long timeout = 10, pTimeout = timeout * 1000;

        redisService.del(key);
        if (redisService.set_xx(key, value, timeout)) {
            logOrThrow("redisSet_xx_exTest fail on sec!");
        }
        if (redisService.ttl(key) != -2) {
            logOrThrow("redisSet_xx_exTest fail on sec + ttl!");
        }
        checkIfEqual(key, null, "redisSet_xx_exTest fail on sec + ttl!");

        redisService.set(key, value);
        if (!redisService.set_xx(key, value2, timeout)) {
            logOrThrow("redisSet_xx_exTest fail on sec2!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_xx_exTest fail on sec2 + ttl!");

        redisService.del(key);
        if (redisService.set_xx_px(key, value, pTimeout)) {
            logOrThrow("redisSet_xx_exTest fail on ms!");
        }
        if (redisService.ttl(key) != -2) {
            logOrThrow("redisSet_xx_exTest fail on ms + ttl!");
        }
        checkIfEqual(key, null, "redisSet_xx_exTest fail on ms + ttl!");

        redisService.set(key, value);
        if (!redisService.set_xx_px(key, value2, pTimeout)) {
            logOrThrow("redisSet_xx_exTest fail on ms2!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_xx_exTest fail on ms2 + ttl!");

        set_xx_exAndCheck(key, value, value2, timeout, TimeUnit.MINUTES, "redisSet_xx_exTest fail on min!");
        set_xx_exAndCheck(key, value, value2, timeout, TimeUnit.HOURS, "redisSet_xx_exTest fail on hour!");
        set_xx_exAndCheck(key, value, value2, timeout, TimeUnit.DAYS, "redisSet_xx_exTest fail on day!");
    }

    public <T> void redisSet_ifeqTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (!redisService.set_ifeq(key, value2, value)) {
            logOrThrow("redisSet_ifeqTest fail on FN!");
        }
        checkIfEqual(key, value2, "redisSet_ifeqTest fail on FN get!");

        if (redisService.set_ifeq(key, value2, value)) {
            logOrThrow("redisSet_ifeqTest fail on FT!");
        }
        checkIfEqual(key, value2, "redisSet_ifeqTest fail on FT get!");
    }

    public <T> void set_ifeq_exAndCheck(String key, T value, T value2, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.set(key, value);
        if (!redisService.set_ifeq_ex(key, value2, value, timeout, timeUnit)) {
            logOrThrow("%s FN!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FN get!");
        if (redisService.set_ifeq_ex(key, value2, value, timeout, timeUnit)) {
            logOrThrow("%s FP!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FP get!");
    }

    public <T> void redisSet_ifeq_exTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000;

        if (!redisService.set_ifeq_ex(key, value2, value, timeout)) {
            logOrThrow("redisSet_ifeq_exTest fail on sec FN!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifeq_exTest fail on sec FN get!");
        if (redisService.set_ifeq_ex(key, value2, value, timeout)) {
            logOrThrow("redisSet_ifeq_exTest fail on sec FP!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifeq_exTest fail on sec FP get!");

        redisService.set(key, value);
        if (!redisService.set_ifeq_px(key, value2, value, pTimeout)) {
            logOrThrow("redisSet_ifeq_exTest fail on ms FN!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifeq_exTest fail on ms FN get!");
        if (redisService.set_ifeq_px(key, value2, value, pTimeout)) {
            logOrThrow("redisSet_ifeq_exTest fail on ms FP!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifeq_exTest fail on ms FP get!");

        set_ifeq_exAndCheck(key, value, value2, timeout, TimeUnit.MINUTES, "redisSet_ifeq_exTest fail on min");
        set_ifeq_exAndCheck(key, value, value2, timeout, TimeUnit.HOURS, "redisSet_ifeq_exTest fail on hour");
        set_ifeq_exAndCheck(key, value, value2, timeout, TimeUnit.DAYS, "redisSet_ifeq_exTest fail on day");
    }

    public <T> void redisSet_ifeq_getTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (!redisService.set_ifeq_get(key, value2, value).equals(value)) {
            logOrThrow("redisSet_ifeq_getTest fail on FN!");
        }
        checkIfEqual(key, value2, "redisSet_ifeq_getTest fail on FN get!");

        if (!redisService.set_ifeq_get(key, value2, value).equals(value2)) {
            logOrThrow("redisSet_ifeq_getTest fail on FT!");
        }
        checkIfEqual(key, value2, "redisSet_ifeq_getTest fail on FT get!");
    }

    public <T> void set_ifeq_get_exAndCheck(String key, T value, T value2, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.set(key, value);
        if (!redisService.set_ifeq_get_ex(key, value2, value, timeout, timeUnit).equals(value)) {
            logOrThrow("%s FN!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FN get!");
        if (!redisService.set_ifeq_get_ex(key, value2, value, timeout, timeUnit).equals(value2)) {
            logOrThrow("%s FP!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FP get!");
    }

    public <T> void redisSet_ifeq_get_exTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000;

        if (!redisService.set_ifeq_get_ex(key, value2, value, timeout).equals(value)) {
            logOrThrow("redisSet_ifeq_get_exTest fail on sec FN!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifeq_get_exTest fail on sec FN get!");
        if (!redisService.set_ifeq_get_ex(key, value2, value, timeout).equals(value2)) {
            logOrThrow("redisSet_ifeq_get_exTest fail on sec FP!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifeq_get_exTest fail on sec FP get!");

        redisService.set(key, value);
        if (!redisService.set_ifeq_get_px(key, value2, value, pTimeout).equals(value)) {
            logOrThrow("redisSet_ifeq_get_exTest fail on ms FN!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifeq_get_exTest fail on ms FN get!");
        if (!redisService.set_ifeq_get_px(key, value2, value, pTimeout).equals(value2)) {
            logOrThrow("redisSet_ifeq_get_exTest fail on ms FP!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifeq_get_exTest fail on ms FP get!");

        set_ifeq_get_exAndCheck(key, value, value2, timeout, TimeUnit.MINUTES, "redisSet_ifeq_get_exTest fail on min");
        set_ifeq_get_exAndCheck(key, value, value2, timeout, TimeUnit.HOURS, "redisSet_ifeq_get_exTest fail on hour");
        set_ifeq_get_exAndCheck(key, value, value2, timeout, TimeUnit.DAYS, "redisSet_ifeq_get_exTest fail on day");
    }

    public <T> void redisSet_ifneTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (!redisService.set_ifne(key, value2, value2)) {
            logOrThrow("redisSet_ifneTest fail on FN!");
        }
        checkIfEqual(key, value2, "redisSet_ifneTest fail on FN get!");

        if (redisService.set_ifne(key, value, value2)) {
            logOrThrow("redisSet_ifneTest fail on FT!");
        }
        checkIfEqual(key, value2, "redisSet_ifneTest fail on FT get!");
    }

    public <T> void set_ifne_exAndCheck(String key, T value, T value2, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.set(key, value);
        if (!redisService.set_ifne_ex(key, value2, value2, timeout, timeUnit)) {
            logOrThrow("%s FN!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FN get!");
        if (redisService.set_ifne_ex(key, value, value2, timeout, timeUnit)) {
            logOrThrow("%s FP!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FP get!");
    }

    public <T> void redisSet_ifne_exTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000;

        if (!redisService.set_ifne_ex(key, value2, value2, timeout)) {
            logOrThrow("redisSet_ifne_exTest fail on sec FN!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifne_exTest fail on sec FN get!");
        if (redisService.set_ifne_ex(key, value, value2, timeout)) {
            logOrThrow("redisSet_ifne_exTest fail on sec FP!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifne_exTest fail on sec FP get!");

        redisService.set(key, value);
        if (!redisService.set_ifne_px(key, value2, value2, pTimeout)) {
            logOrThrow("redisSet_ifne_exTest fail on ms FN!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifne_exTest fail on ms FN get!");
        if (redisService.set_ifne_px(key, value, value2, pTimeout)) {
            logOrThrow("redisSet_ifne_exTest fail on ms FP!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifne_exTest fail on ms FP get!");

        set_ifne_exAndCheck(key, value, value2, timeout, TimeUnit.MINUTES, "redisSet_ifne_exTest fail on min");
        set_ifne_exAndCheck(key, value, value2, timeout, TimeUnit.HOURS, "redisSet_ifne_exTest fail on hour");
        set_ifne_exAndCheck(key, value, value2, timeout, TimeUnit.DAYS, "redisSet_ifne_exTest fail on day");
    }

    public <T> void redisSet_ifne_getTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (!redisService.set_ifne_get(key, value2, value2).equals(value)) {
            logOrThrow("redisSet_ifne_getTest fail on FN!");
        }
        checkIfEqual(key, value2, "redisSet_ifne_getTest fail on FN get!");

        if (!redisService.set_ifne_get(key, value, value2).equals(value2)) {
            logOrThrow("redisSet_ifne_getTest fail on FT!");
        }
        checkIfEqual(key, value2, "redisSet_ifne_getTest fail on FT get!");
    }

    public <T> void set_ifne_get_exAndCheck(String key, T value, T value2, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        redisService.set(key, value);
        if (!redisService.set_ifne_get_ex(key, value2, value2, timeout, timeUnit).equals(value)) {
            logOrThrow("%s FN!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FN get!");
        if (!redisService.set_ifne_get_ex(key, value, value2, timeout, timeUnit).equals(value2)) {
            logOrThrow("%s FP!", errorMsg);
        }
        checkTtlIfEqual(key, value2, timeout, timeUnit, errorMsg + " FP get!");
    }

    public <T> void redisSet_ifne_get_exTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000;

        if (!redisService.set_ifne_get_ex(key, value2, value2, timeout).equals(value)) {
            logOrThrow("redisSet_ifne_get_exTest fail on sec FN!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifne_get_exTest fail on sec FN get!");
        if (!redisService.set_ifne_get_ex(key, value, value2, timeout).equals(value2)) {
            logOrThrow("redisSet_ifne_get_exTest fail on sec FP!");
        }
        checkTtlIfEqual(key, value2, timeout, TimeUnit.SECONDS, "redisSet_ifne_get_exTest fail on sec FP get!");

        redisService.set(key, value);
        if (!redisService.set_ifne_get_px(key, value2, value2, pTimeout).equals(value)) {
            logOrThrow("redisSet_ifne_get_exTest fail on ms FN!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifne_get_exTest fail on ms FN get!");
        if (!redisService.set_ifne_get_px(key, value, value2, pTimeout).equals(value2)) {
            logOrThrow("redisSet_ifne_get_exTest fail on ms FP!");
        }
        checkPttlIfEqual(key, value2, pTimeout, "redisSet_ifne_get_exTest fail on ms FP get!");

        set_ifne_get_exAndCheck(key, value, value2, timeout, TimeUnit.MINUTES, "redisSet_ifne_get_exTest fail on min");
        set_ifne_get_exAndCheck(key, value, value2, timeout, TimeUnit.HOURS, "redisSet_ifne_get_exTest fail on hour");
        set_ifne_get_exAndCheck(key, value, value2, timeout, TimeUnit.DAYS, "redisSet_ifne_get_exTest fail on day");
    }


    public <T> void redisExpireOptionTest(String key, T value)
    {
        redisExpireOptionTest(key, value, TimeUnit.SECONDS, (timeout, expirationOptEnum)
                -> redisService.expire(key, timeout, expirationOptEnum));
        redisExpireOptionTest(key, value, TimeUnit.MILLISECONDS, (timeout, expirationOptEnum)
                -> redisService.pexpire(key, timeout, expirationOptEnum));
    }

    private <T> void checkTtlOrPttl(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        if (timeUnit == TimeUnit.MILLISECONDS) {
            checkPttlIfEqual(key, value, timeout, errorMsg);
        } else {
            checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);
        }
    }

    private <T> void redisExpireOptionTest(String key, T value, TimeUnit timeUnit,
                                           BiFunction<Long, ExpirationOptEnum, Boolean> expireFunc)
    {
        long timeout = 10, sub = 1;
        if (timeUnit == TimeUnit.MILLISECONDS) {
            timeout *= 1000;
            sub *= 100;
        }
        long newTimeout = timeout * 2;
        redisService.set(key, value);

        // no expire time (nx/xx)
        if (expireFunc.apply(timeout, ExpirationOptEnum.XX)) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] xx!");
        }
        if (redisService.ttl(key) != -1) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] xx + ttl!");
        }
        checkIfEqual(key, value, "redisExpireOptionTest fail on no expire time + expire [key] [seconds] xx + ttl!");

        if (!expireFunc.apply(timeout, ExpirationOptEnum.NX)) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] nx!");
        }
        checkTtlOrPttl(key, value, timeout, timeUnit,
                "redisExpireOptionTest fail on no expire time + expire [key] [seconds] nx + ttl!");

        // with expire time (nx/xx)
        expireFunc.apply(timeout, ExpirationOptEnum.ALWAYS);
        if (expireFunc.apply(newTimeout, ExpirationOptEnum.NX)) {
            logOrThrow("redisExpireOptionTest fail on with expire time + expire [key] [seconds] nx!");
        }
        checkTtlOrPttl(key, value, timeout, timeUnit,
                "redisExpireOptionTest fail on with expire time + expire [key] [seconds] nx + ttl!");

        if (!expireFunc.apply(newTimeout, ExpirationOptEnum.XX)) {
            logOrThrow("redisExpireOptionTest fail on with expire time + expire [key] [seconds] xx!");
        }
        checkTtlOrPttl(key, value, newTimeout, timeUnit,
                "redisExpireOptionTest fail on with expire time + expire [key] [seconds] xx + ttl!");

        // with expire time (gt/lt)
        expireFunc.apply(newTimeout, ExpirationOptEnum.ALWAYS);
        if (expireFunc.apply(newTimeout - sub, ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireOptionTest fail on less expire time + expire [key] [seconds] gt!");
        }
        checkTtlOrPttl(key, value, newTimeout, timeUnit,
                "redisExpireOptionTest fail on less expire time + expire [key] [seconds] gt + ttl!");

        if (!expireFunc.apply(timeout, ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireOptionTest fail on less expire time + expire [key] [seconds] lt!");
        }
        checkTtlOrPttl(key, value, timeout, timeUnit,
                "redisExpireOptionTest fail on less expire time + expire [key] [seconds] lt + ttl!");

        expireFunc.apply(timeout, ExpirationOptEnum.ALWAYS);
        if (expireFunc.apply(timeout + sub * 2, ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireOptionTest fail on more expire time + expire [key] [seconds] lt!");
        }
        checkTtlOrPttl(key, value, timeout, timeUnit,
                "redisExpireOptionTest fail on more expire time + expire [key] [seconds] lt + ttl!");

        if (!expireFunc.apply(newTimeout, ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireOptionTest fail on more expire time + expire [key] [seconds] gt!");
        }
        checkTtlOrPttl(key, value, newTimeout, timeUnit,
                "redisExpireOptionTest fail on more expire time + expire [key] [seconds] gt + ttl!");

        // no expire time (gt/lt)
        redisService.set(key, value);

        if (expireFunc.apply(timeout, ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] gt!");
        }
        if (redisService.ttl(key) != -1) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] gt + ttl!");
        }
        checkIfEqual(key, value, "redisExpireOptionTest fail on no expire time + expire [key] [seconds] gt + ttl!");

        if (!expireFunc.apply(timeout, ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireOptionTest fail on no expire time + expire [key] [seconds] lt!");
        }
        checkTtlOrPttl(key, value, timeout, timeUnit,
                "redisExpireOptionTest fail on no expire time + expire [key] [seconds] lt + ttl!");
    }

    public <T> void redisExpireAtOptionTest(String key, T value)
    {
        redisExpireAtOptionTest(key, value, TimeUnit.SECONDS, (timestamp, expirationOptEnum)
                -> redisService.expireAt(key, timestamp, expirationOptEnum));
        redisExpireAtOptionTest(key, value, TimeUnit.MILLISECONDS, (timestamp, expirationOptEnum)
                -> redisService.pexpireAt(key, timestamp, expirationOptEnum));
    }

    private <T> void redisExpireAtOptionTest(String key, T value, TimeUnit timeUnit,
                                             BiFunction<Long, ExpirationOptEnum, Boolean> expireAtFunc)
    {
        long timeout = 10, sub = 1, timestampDividedBy = 1000, timestamp;
        if (timeUnit == TimeUnit.MILLISECONDS) {
            timeout *= 1000;
            sub *= 100;
            timestampDividedBy /= 1000;
        }
        long newTimeout = timeout * 2;
        redisService.set(key, value);

        // no expire time (nx/xx)
        if (expireAtFunc.apply(timeoutToExpireTime(timeout, timestampDividedBy), ExpirationOptEnum.XX)) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] xx!");
        }
        if (redisService.expireTime(key) != -1) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] xx + expireTime!");
        }
        checkIfEqual(key, value,
                "redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] xx + expireTime!");

        if (!expireAtFunc.apply((timestamp = timeoutToExpireTime(timeout, timestampDividedBy)), ExpirationOptEnum.NX)) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] nx!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] nx + expireTime!");

        // with expire time (nx/xx)
        if (expireAtFunc.apply(timeoutToExpireTime(newTimeout, timestampDividedBy), ExpirationOptEnum.NX)) {
            logOrThrow("redisExpireAtOptionTest fail on with expire time + expire [key] [seconds] nx!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireOptionTest fail on with expire time + expire [key] [seconds] nx + expireTime!");

        if (!expireAtFunc.apply((timestamp = timeoutToExpireTime(newTimeout, timestampDividedBy)), ExpirationOptEnum.XX)) {
            logOrThrow("redisExpireAtOptionTest fail on with expire time + expire [key] [seconds] xx!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on with expire time + expire [key] [seconds] xx + expireTime!");

        // with expire time (gt/lt)
        if (expireAtFunc.apply(timeoutToExpireTime(newTimeout, timestampDividedBy) - sub, ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireAtOptionTest fail on less expire time + expire [key] [seconds] gt!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on less expire time + expire [key] [seconds] gt + expireTime!");

        if (!expireAtFunc.apply((timestamp = timeoutToExpireTime(timeout, timestampDividedBy)), ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireAtOptionTest fail on less expire time + expire [key] [seconds] lt!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on less expire time + expire [key] [seconds] lt + expireTime!");

        if (expireAtFunc.apply(timeoutToExpireTime(timeout, timestampDividedBy) + sub * 2, ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireAtOptionTest fail on more expire time + expire [key] [seconds] lt!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireOptionTest fail on more expire time + expire [key] [seconds] lt + expireTime!");

        if (!expireAtFunc.apply((timestamp = timeoutToExpireTime(newTimeout, timestampDividedBy)), ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireAtOptionTest fail on more expire time + expire [key] [seconds] gt!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on more expire time + expire [key] [seconds] gt + expireTime!");

        // no expire time (gt/lt)
        redisService.set(key, value);

        if (expireAtFunc.apply(timeoutToExpireTime(timeout, timestampDividedBy), ExpirationOptEnum.GT)) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] gt!");
        }
        if (redisService.expireTime(key) != -1) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] gt + ttl!");
        }
        checkIfEqual(key, value, "redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] gt + ttl!");

        if (!expireAtFunc.apply((timestamp = timeoutToExpireTime(timeout, timestampDividedBy)), ExpirationOptEnum.LT)) {
            logOrThrow("redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] lt!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit,
                "redisExpireAtOptionTest fail on no expire time + expire [key] [seconds] lt + ttl!");
    }

    /**
     * expire + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void expireAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        if (!redisService.expire(key, timeout, timeUnit)) {
            logOrThrow(errorMsg);
        }
        checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);
    }

    public <T> void redisExpireText(String key, T value)
    {
        long timeout = 10, pTimeout = timeout * 1000;
        redisService.del(key);
        if (redisService.expire(key, timeout, TimeUnit.SECONDS, true)) {
            logOrThrow("redisExpireText fail on del + expire!");
        }
        checkIfEqual(key, null, "redisExpireText fail on del + expire!");
        if (redisService.expire(key, pTimeout, TimeUnit.MILLISECONDS, true)) {
            logOrThrow("redisExpireText fail on del + pexpire!");
        }
        checkIfEqual(key, null, "redisExpireText fail on del + pexpire!");
        redisService.set(key, value);

        if (!redisService.expire(key, timeout)) {
            logOrThrow("redisExpireText fail on sec!");
        }
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisExpireText fail on sec!");

        if (!redisService.pexpire(key, pTimeout)) {
            logOrThrow("redisExpireText fail on ms!");
        }
        checkPttlIfEqual(key, value, pTimeout, "redisExpireText fail on ms!");

        expireAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisExpireText fail on min!");
        expireAndCheck(key, value, timeout, TimeUnit.HOURS, "redisExpireText fail on hour!");
        expireAndCheck(key, value, timeout, TimeUnit.DAYS, "redisExpireText fail on day!");
    }

    /**
     * expireAt + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void expireAtAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg,
                                     long timestampDividedBy)
    {
        long timestamp = timeoutToExpireTime(timeout, timestampDividedBy);
        if (!redisService.expireAt(key, timestamp, timeUnit)) {
            logOrThrow(errorMsg);
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit, errorMsg);
        checkIfEqual(key, value, errorMsg);
    }

    public <T> void redisExpireAtText(String key, T value)
    {
        long timeout = 10, pTimeout = timeout * 1000, timestampDividedBy = 1000,
                timestamp = timeoutToExpireTime(timeout, timestampDividedBy), pexpireTime;
        redisService.del(key);
        if (redisService.expireAt(key, timestamp, TimeUnit.SECONDS, true)) {
            logOrThrow("redisExpireAtText fail on del + expireAt!");
        }
        checkIfEqual(key, null, "redisExpireAtText del + expireAt!");
        if (redisService.expireAt(key, pTimeout + TimeUtil.getTimestamp(), TimeUnit.MILLISECONDS, true)) {
            logOrThrow("redisExpireAtText fail on del + pexpireAt!");
        }
        checkIfEqual(key, null, "redisExpireAtText del + pexpireAt!");
        redisService.set(key, value);

        if (!redisService.expireAt(key, timestamp)) {
            logOrThrow("redisExpireAtText fail on sec!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, TimeUnit.SECONDS, "redisExpireAtText fail on sec!");
        checkIfEqual(key, value, "redisExpireAtText fail on sec!");

        if (!redisService.pexpireAt(key, (timestamp = pTimeout + TimeUtil.getTimestamp()))) {
            logOrThrow("redisExpireAtText fail on ms!");
        }
        if ((pexpireTime = redisService.pexpireTime(key)) != timestamp) {
            logOrThrow("redisExpireAtText fail on ms! pexpireTime=%s, pTimestamp=%s", pexpireTime, timestamp);
        }
        checkIfEqual(key, value, "redisExpireAtText fail on ms!");

        timestampDividedBy *= 60;
        expireAtAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisExpireAtText fail on min!", timestampDividedBy);

        timestampDividedBy *= 60;
        expireAtAndCheck(key, value, timeout, TimeUnit.HOURS, "redisExpireAtText fail on hour!", timestampDividedBy);

        timestampDividedBy *= 24;
        expireAtAndCheck(key, value, timeout, TimeUnit.DAYS, "redisExpireAtText fail on day!", timestampDividedBy);
    }

    public <T> void redisPersistTest(String key, T value)
    {
        redisService.del(key);
        if (redisService.persist(key)) {
            logOrThrow("redisPersistTest fail on del + persist!");
        }
        checkIfEqual(key, null, "redisPersistTest fail on del + persist + get!");
        if (redisService.ttl(key) != -2 || redisService.expireTime(key) != -2) {
            logOrThrow("redisPersistTest fail on del + persist + ttl/expireTime!");
        }
        checkIfEqual(key, null, "redisPersistTest fail on del + persist + ttl/expireTime + get!");

        redisService.set(key, value);
        if (redisService.persist(key)) {
            logOrThrow("redisPersistTest fail on set + persist!");
        }
        checkIfEqual(key, value, "redisPersistTest fail on set + persist + get!");
        if (redisService.ttl(key) != -1 || redisService.expireTime(key) != -1) {
            logOrThrow("redisPersistTest fail on set + persist + ttl/expireTime!");
        }
        checkIfEqual(key, value, "redisPersistTest fail on set + persist + ttl/expireTime + get!");

        redisService.set(key, value, 10);
        if (!redisService.persist(key)) {
            logOrThrow("redisPersistTest fail on set_ex + persist!");
        }
        checkIfEqual(key, value, "redisPersistTest fail on set_ex + persist + get!");
        if (redisService.ttl(key) != -1 || redisService.expireTime(key) != -1) {
            logOrThrow("redisPersistTest fail on set_ex + persist + ttl/expireTime!");
        }
        checkIfEqual(key, value, "redisPersistTest fail on set_ex + persist + ttl/expireTime + get!");
    }


    /**
     * getex + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void getExAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg)
    {
        if (!redisService.getEx(key, timeout, timeUnit).equals(value)) {
            logOrThrow(errorMsg);
        }
        checkTtlIfEqual(key, value, timeout, timeUnit, errorMsg);
    }

    public <T> void redisGetExTest(String key, T value)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000;

        if (!redisService.getEx(key, timeout).equals(value)) {
            logOrThrow("redisGetExTest fail on sec!");
        }
        checkTtlIfEqual(key, value, timeout, TimeUnit.SECONDS, "redisGetExTest fail on sec!");

        if (!redisService.getEx_px(key, pTimeout).equals(value)) {
            logOrThrow("redisGetExTest fail on ms!");
        }
        checkPttlIfEqual(key, value, pTimeout, "redisGetExTest fail on ms!");

        getExAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisGetExTest fail on min!");
        getExAndCheck(key, value, timeout, TimeUnit.HOURS, "redisGetExTest fail on hour!");
        getExAndCheck(key, value, timeout, TimeUnit.DAYS, "redisGetExTest fail on day!");
    }

    /**
     * getex_at + check
     * @see checkTtlIfEqual(String, T, long, TimeUnit, String)
     */
    public <T> void getEx_atAndCheck(String key, T value, long timeout, TimeUnit timeUnit, String errorMsg,
                                     long timestampDividedBy)
    {
        long timestamp = timeoutToExpireTime(timeout, timestampDividedBy);
        if (!redisService.getEx_at(key, timestamp, timeUnit).equals(value)) {
            logOrThrow(errorMsg);
        }
        checkExpireTimeIfEqual(key, value, timestamp, timeUnit, errorMsg);
    }

    public <T> void redisGetEx_atTest(String key, T value)
    {
        redisService.set(key, value);
        long timeout = 10, pTimeout = timeout * 1000, timestampDividedBy = 1000, timestamp, pexpireTime;

        if (!redisService.getEx_at(key, (timestamp = timeoutToExpireTime(timeout, timestampDividedBy))).equals(value)) {
            logOrThrow("redisGetExAtTest fail on sec!");
        }
        checkExpireTimeIfEqual(key, value, timestamp, TimeUnit.SECONDS, "redisGetExAtTest fail on sec!");

        if (!redisService.getEx_pxAt(key, (timestamp = pTimeout + TimeUtil.getTimestamp())).equals(value)) {
            logOrThrow("redisGetExAtTest fail on ms!");
        }
        if ((pexpireTime = redisService.pexpireTime(key)) != timestamp) {
            logOrThrow("redisGetExAtTest fail on ms! pexpireTime=%s, pTimestamp=%s", pexpireTime, timestamp);
        }
        checkIfEqual(key, value, "redisGetExAtTest fail on ms!");

        timestampDividedBy *= 60;
        getEx_atAndCheck(key, value, timeout, TimeUnit.MINUTES, "redisGetExAtTest fail on min", timestampDividedBy);

        timestampDividedBy *= 60;
        getEx_atAndCheck(key, value, timeout, TimeUnit.HOURS, "redisGetExAtTest fail on hour", timestampDividedBy);

        timestampDividedBy *= 24;
        getEx_atAndCheck(key, value, timeout, TimeUnit.DAYS, "redisGetExAtTest fail on day", timestampDividedBy);
    }

    public <T> void redisGetEx_persistTest(String key, T value)
    {
        redisService.set(key, value, 10);
        if (!redisService.getEx_persist(key).equals(value)) {
            logOrThrow("redisGetEx_persistTest fail on getex!");
        }
        if (redisService.expireTime(key) != -1) {
            logOrThrow("redisGetEx_persistTest fail on getex + expireTime!");
        }
    }

    public <T> void redisSet_getAndGetDelTest(String key, T value, T value2)
    {
        redisService.del(key);
        if (redisService.setGet(key, value) != null) {
            logOrThrow("redisSet_getAndGetDelTest fail on del + set_get");
        }
        checkIfEqual(key, value, "redisSet_getAndGetDelTest fail on del + set_get + get");
        if (!redisService.setGet(key, value2).equals(value)) {
            logOrThrow("redisSet_getAndGetDelTest fail on set + set_get");
        }
        checkIfEqual(key, value2, "redisSet_getAndGetDelTest fail on set + set_get + get");

        redisService.del(key);
        if (redisService.getSet(key, value) != null) {
            logOrThrow("redisSet_getAndGetDelTest fail on del + getset");
        }
        checkIfEqual(key, value, "redisSet_getAndGetDelTest fail on del + getset + get");
        if (!redisService.getSet(key, value2).equals(value)) {
            logOrThrow("redisSet_getAndGetDelTest fail on set + getset");
        }
        checkIfEqual(key, value2, "redisSet_getAndGetDelTest fail on set + getset + get");

        if (!redisService.getDel(key).equals(value2)) {
            logOrThrow("redisSet_getAndGetDelTest fail on set + getdel");
        }
        checkIfEqual(key, null, "redisSet_getAndGetDelTest fail on set + getdel + get");
        if (redisService.getDel(key) != null) {
            logOrThrow("redisSet_getAndGetDelTest fail on del + getdel");
        }
        checkIfEqual(key, null, "redisSet_getAndGetDelTest fail on del + getdel + get");
    }


    public <T> void redisDelTest(String key, T value)
    {
        redisService.del(key);
        if (redisService.del(key)) {
            logOrThrow("redisDelTest fail on del + del!");
        }

        redisService.set(key, value);
        if (!redisService.exists(key)) {
            logOrThrow("redisDelTest fail on set + exists!");
        }

        if (!redisService.del(key)) {
            logOrThrow("redisDelTest fail on set + del!");
        }
        if (redisService.exists(key)) {
            logOrThrow("redisDelTest fail on del + exists!");
        }
    }

    public <T> void redisDelListTest(String key, T value)
    {
        String key2 = key + "2";
        redisService.del(key);
        redisService.del(key2);

        redisService.set(key, value);
        if (redisService.del(key, key2) != 1) {
            logOrThrow("redisDelListTest fail on set + del!");
        }
        checkIfEqual(key, null, "redisDelListTest fail on set + del!");
        checkIfEqual(key2, null, "redisDelListTest fail on set + del!");

        redisService.set(key, value);
        redisService.set(key2, value);
        if (redisService.del(key, key2) != 2) {
            logOrThrow("redisDelListTest fail on set + set + del!");
        }
        checkIfEqual(key, null, "redisDelListTest fail on set + set + del!");
        checkIfEqual(key2, null, "redisDelListTest fail on set + set + del!");
    }

    public <T> void redisDelEx_ifeqTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (redisService.delex_ifeq(key, value2)) {
            logOrThrow("redisDelEx_ifeqTest fail on FP!");
        }
        checkIfEqual(key, value, "redisDelEx_ifeqTest fail on FP get!");

        if (!redisService.delex_ifeq(key, value)) {
            logOrThrow("redisDelEx_ifeqTest fail on FN!");
        }
        checkIfEqual(key, null, "redisDelEx_ifeqTest fail on FN get!");
    }

    public <T> void redisDelEx_ifneTest(String key, T value, T value2)
    {
        redisService.set(key, value);
        if (redisService.delex_ifne(key, value)) {
            logOrThrow("redisDelEx_ifneTest fail on FP!");
        }
        checkIfEqual(key, value, "redisDelEx_ifneTest fail on FP get!");

        if (!redisService.delex_ifne(key, value2)) {
            logOrThrow("redisDelEx_ifneTest fail on FN!");
        }
        checkIfEqual(key, null, "redisDelEx_ifneTest fail on FN get!");
    }

    private void logOrThrow(String format, Object... args)
    {
        String errorMsg = String.format(format, args);
        Exception e = new RuntimeException(errorMsg);
        exceptionLogAndThrow(e);
        throw new AfterExceptionLogException(e);
        // log.error(errorMsg);
    }
}
