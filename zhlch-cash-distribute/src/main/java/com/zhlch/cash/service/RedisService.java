package com.zhlch.cash.service;

import com.zhlch.cash.enums.ExpirationOptEnum;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.V3_4.ZhlchRedisOperationsV3_4;
import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;
import org.springframework.data.redis.core.V3_4.expire.ExpireChanges;
import org.springframework.data.redis.core.V4_0.ZhlchRedisOperationsV4_0;
import org.springframework.data.redis.core.V4_0.ZhlchValueOperationsV4_0;
import org.springframework.data.redis.core.V4_1.ZhlchRedisOperationsV4_1;
import org.springframework.data.redis.core.V4_1.ZhlchValueOperationsV4_1;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrExSpec;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrexValue;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static com.zhlch.util.ObjUtil.requireNotNullPointer;

/**
 * Version correspondence: 版本对应关系：
 * <li>springboot2.5.x-2.7.x data redis - lettuce6.1</li>
 * <li>springboot3.0.x-3.1.x data redis - lettuce6.2 - redis6.x/7.0 (lettuce6.2+)</li>
 * <li>springboot3.2.x-4.0.x data redis - lettuce6.x - redis6.x/7.0 (lettuce6.2+)</li>
 * <pre>  springboot4.0.x does not implement   all commonly used new feature of Redis6.x,
 *        but lettuce6.2 has implemented all commonly used new feature of Redis7.0.</pre>
 * <pre>  springboot4.0.x 并没有把所有的 Redis6.x 常用新特性实现，但 lettuce6.2 已实现所有 Redis7.0 常用新特性</pre>
 * <li>springboot4.1.x data redis - lettuce7.5 - redis8.4 (lettuce7.1+)</li>
 * <li>springboot4.2.0 data redis - lettuce7.8 - redis8.8 (lettuce7.6+)</li>
 * @author zhlch
 * @date 2026/11/16
 */
@Slf4j
public class RedisService
{
    /**
     * <pre> The return operations contain a number of commands
     * that have not implemented by spring-data-redis 4.2.0.</pre>
     * <pre> 返回中含有 spring-data-redis 4.2.0 中未实现的方法：</pre>
     * <ol>
     *      <li>increx (Include arguments, byint/byfloat lbound ubound saturate ex/px/exat/pxat/persist enx.)</li>
     *      <li>setGet(key, value) without any other argument 无其他参数选项</li>
     *      <li>getExpireTime()</li>
     * </ol>
     * @return ZhlchRedisOperationsV4_1 is the subinterface of RedisOperations.
     * @see ZhlchRedisOperationsV4_1
     */
    private ZhlchRedisOperationsV4_1<String, Object> getRedisOperationsV4_1()
    {
        return (ZhlchRedisOperationsV4_1<String, Object>) redisOperations;
    }

    private ZhlchValueOperationsV4_1<String, Object> opsForValueV4_1()
    {
        return getRedisOperationsV4_1().opsForValue();
    }

    /**
     * <pre> The return operations contain a number of commands
     * that have not implemented by spring-data-redis 4.0.x.</pre>
     * <pre> 返回中含有 spring-data-redis 4.0.x 中未实现的方法：</pre>
     * <ol>
     *      <li>set ifeq/ifne keepttl</li>
     *      <li>set get</li>
     *      <li>set, getex with argument, exat/pxat. (Original only has argument, ex/px.)
     *      set, getex 设置过期时间 (原来只能设置过期时间间隔)</li>
     *      <li>delex ifeq/ifne</li>
     * </ol>
     * @return ZhlchRedisOperationsV4_0 is the indirect subinterface of RedisOperations.
     * @see ZhlchRedisOperationsV4_0
     */
    private ZhlchRedisOperationsV4_0<String, Object> getRedisOperationsV4_0()
    {
        return (ZhlchRedisOperationsV4_0<String, Object>) redisOperations;
    }

    private ZhlchValueOperationsV4_0<String, Object> opsForValueV4_0()
    {
        return getRedisOperationsV4_0().opsForValue();
    }

    /**
     * <pre> The return operations contain 1 command
     * that have not implemented by spring-data-redis 3.4.x.</pre>
     * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
     * <ol>
     *      <li>(p)expire(at) with argument, gt/lt</li>
     * </ol>
     * @return ZhlchRedisOperationsV3_4 is the indirect subinterface of RedisOperations.
     * @see ZhlchRedisOperationsV3_4
     */
    private ZhlchRedisOperationsV3_4<String, Object> getRedisOperationsV3_4()
    {
        return (ZhlchRedisOperationsV3_4<String, Object>) redisOperations;
    }

    // /**
    //  * There is no additional impl in ZhlchValueOperationsV3_4, so the code is commented out.
    //  */
    // private ZhlchValueOperationsV3_4<String, Object> opsForValueV3_4()
    // {
    //     return getRedisOperationsV3_4().opsForValue();
    // }
    /**
     * <div> In what situation, return null, when the class type of return value is Boolean/Long/Double?</div>
     * <div> @return 返回 Boolean/Long/Double 时，什么时候返回 null?</div>
     * <pre>
     * spring data comment：null when used in pipeline / transaction.
     * It means only when used in pipeline / transaction, return null;
     *      else if the class type of return value is Boolean/Long/Double, return nonnull.
     * Reason: It will finally call the method, invoke() -> doInvoke(), of LettuceConnection.
     *      isPipelined() and isQueueing() (This is transaction) will return null;
     *      else return the return value of Redis, and in the situation, when return Boolean/Long/Double,
     *      Redis will not return null.</pre>
     * <pre>
     * spring data 注释：null when used in pipeline / transaction.
     * 意思是只有 pipeline / transaction 时必返回 null。其他的返回 Boolean/Long/Double 时，都不返回 null
     * 原因是最后都会调用 LettuceConnection 的 invoke() -> doInvoke()
     *      isPipelined() 和 isQueueing() (这个指事务) 时返回 null；
     *      其他的时候正常返回 Redis 的返回值，而要返回 Boolean/Long/Double 时，Redis 都不会返回 null</pre>
     */
    @Autowired
    @Qualifier("zhlchRedisTemplate")
    private RedisOperations<String, Object> redisOperations;


    /**
     * Without any optional argument is equivalent to "incr by 1". 没有任何参数，等同于 incr by 1
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Integer> incrEx(String key)
    {
        return opsForValueV4_1().incrEx(key);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Integer> incrEx(String key, int delta)
    {
        return opsForValueV4_1().incrEx(key, delta);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Integer> incrEx(String key, Integer delta, @Nullable Integer lbound,
                                            @Nullable Integer ubound, boolean saturate)
    {
        return opsForValueV4_1().incrEx(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate));
    }

    /**
     * @param delta can be negative. When delta is null, default is 1. delta 可以为负数。当 delta 为 null 时，默认为1
     * @param lbound Null lbound means no lower bound limit. 为 null 时，不设置下限
     * @param ubound Null ubound means no upper bound limit. 为 null 时，不设置上限
     * @param saturate True means:
     * <ol>
     *      <li>When old value + delta < lbound, increment = lbound - old value.</li>
     *      <li>When old value + delta > ubound, increment = ubound - old value.</li>
     * </ol><pre>
     * If saturate is true and enx is false, expiration will be set anyway,
     * even when increment is 0, which means out of bound.
     * Unless, after executed command, key does not exist.
     * This can only be happened when key did not exist before execute command,
     * increment is 0 and saturate is false.</pre>
     *
     * @param enx <pre> This argument is unrelated to value increment, and only related to expired time.
     * True means only if key does not have expired time, set (expired time/expired time interval)</pre>
     *            <pre> enx 这个参数选项跟需要 incr 的值的变化无关，只跟过期时间有关
     * true 指只有在 key 不存在过期时间时，才设置(过期时间/过期时间间隔)</pre>
     * @return value and increment
     * @see incrEx(String, Consumer)
     * @since Redis 8.8, Valkey 9.2
     */
    public ZhlchIncrexValue<Integer> incrEx(
            String key, Integer delta, @Nullable Integer lbound, @Nullable Integer ubound, boolean saturate,
            Expiration expiration, boolean enx)
    {
        return opsForValueV4_1().incrEx(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate).expiration(expiration, enx));
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Integer> incrEx(String key, Consumer<ZhlchIncrExSpec<Integer>> zhlchIncrExSpecConsumer)
    {
        return opsForValueV4_1().incrEx(key, zhlchIncrExSpecConsumer);
    }

    /**
     * Without any optional argument is equivalent to "incr by 1". 没有任何参数，等同于 incr by 1
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Long> incrExByLong(String key)
    {
        return opsForValueV4_1().incrExByLong(key);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Long> incrExByLong(String key, long delta)
    {
        return opsForValueV4_1().incrExByLong(key, delta);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Long> incrExByLong(String key, Long delta, @Nullable Long lbound,
                                               @Nullable Long ubound, boolean saturate)
    {
        return opsForValueV4_1().incrExByLong(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate));
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Long> incrExByLong(
            String key, Long delta, @Nullable Long lbound, @Nullable Long ubound, boolean saturate,
            Expiration expiration, boolean enx)
    {
        return opsForValueV4_1().incrExByLong(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate).expiration(expiration, enx));
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     */
    public ZhlchIncrexValue<Long> incrExByLong(String key, Consumer<ZhlchIncrExSpec<Long>> zhlchIncrExSpecConsumer)
    {
        return opsForValueV4_1().incrExByLong(key, zhlchIncrExSpecConsumer);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(String key, double delta)
    {
        return opsForValueV4_1().incrExByDouble(key, delta);
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(String key, Double delta, @Nullable Double lbound,
                                                   @Nullable Double ubound, boolean saturate)
    {
        return opsForValueV4_1().incrExByDouble(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate));
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(
            String key, Double delta, @Nullable Double lbound, @Nullable Double ubound, boolean saturate,
            Expiration expiration, boolean enx)
    {
        return opsForValueV4_1().incrExByDouble(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate).expiration(expiration, enx));
    }

    /**
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(String key, Consumer<ZhlchIncrExSpec<Double>> zhlchIncrExSpecConsumer)
    {
        return opsForValueV4_1().incrExByDouble(key, zhlchIncrExSpecConsumer);
    }

    /**
     * incrExByFloat() only remains 2 decimal places. 只保留2位小数
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(String key, float delta)
    {
        return opsForValueV4_1().incrExByFloat(key, delta);
    }

    /**
     * incrExByFloat() only remains 2 decimal places. 只保留2位小数
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(String key, Float delta, @Nullable Float lbound,
                                                 @Nullable Float ubound, boolean saturate)
    {
        return opsForValueV4_1().incrExByFloat(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate));
    }

    /**
     * incrExByFloat() only remains 2 decimal places. 只保留2位小数
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(
            String key, Float delta, @Nullable Float lbound, @Nullable Float ubound, boolean saturate,
            Expiration expiration, boolean enx)
    {
        return opsForValueV4_1().incrExByFloat(key, zhlchIncrExSpec ->
                zhlchIncrExSpec.incrBy(delta).bounds(lbound, ubound, saturate).expiration(expiration, enx));
    }

    /**
     * incrExByFloat() only remains 2 decimal places. 只保留2位小数
     * @see incrEx(String, Integer, Integer, Integer, boolean, Expiration, boolean)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(String key, Consumer<ZhlchIncrExSpec<Float>> zhlchIncrExSpecConsumer)
    {
        return opsForValueV4_1().incrExByFloat(key, zhlchIncrExSpecConsumer);
    }

    /**
     * @return <pre> Return: If deleted by this command.
     * (If key did not exist before execute this command, return false.)</pre>
     * <pre> 是否被这条命令删除 (如果在执行这条命令之前就不存在，则返回 false)</pre>
     * @see redisOperations
     * @since Redis 8.4, Valkey 9.0
     */
    public <T> Boolean delex_ifeq(String key, T ifeq)
    {
        requireNotNullPointer(ifeq, () -> "T ifeq must not be null, because null would be serialized to empty string, " +
                "and it actually does nothing that only delete when null. " +
                "If you need delex ifeq \"null\", please use \"null\" string.\n" +
                "T ifeq 不能为 null: 其一 null 会被 serializer 序列化为空字符串；" +
                "其二“仅当值为 null 时删除”这个逻辑等于什么都没做，因为值只有在 key 不存在时为 null。" +
                "若需要为 \"null\" 字符串时删除，请使用 \"null\" 字符串。");
        return getRedisOperationsV4_0().delete(key, deleteSpec -> deleteSpec.ifEquals().value(ifeq));
    }

    /**
     * @see delex_ifeq
     * @since Redis 8.4; the command delex since Valkey 9.0, argument ifne since Valkey 9.2
     */
    public <T> Boolean delex_ifne(String key, T ifne)
    {
        requireNotNullPointer(ifne, () -> "T ifne must not be null, because null would be serialized to empty string, " +
                "and it actually deletes anyway that only delete when nonnull. Please use the command, del, instead. " +
                "If you need delex ifne \"null\", please use \"null\" string.\n" +
                "T ifne 不能为 null: 其一 null 会被 serializer 序列化为空字符串；" +
                "其二“仅当值不为 null 时删除”这个逻辑等于不管怎样都要删，因为值只有在 key 不存在时为 null，这时请使用 del。" +
                "若需要不为 \"null\" 字符串时删除，请使用 \"null\" 字符串。");
        return getRedisOperationsV4_0().delete(key, deleteSpec -> deleteSpec.ifNotEquals().value(ifne));
    }

    /**
     * @see set_ifeq_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifeq(String key, T value, T ifeq)
    {
        assertIfeqNotNull(ifeq);
        return opsForValueV4_0().set(key, value, setSpec -> setSpec.ifEquals().value(ifeq));
    }

    /** unit：second
     * @see set_ifeq_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifeq_ex(String key, T value, T ifeq, long timeout)
    {
        assertIfeqNotNull(ifeq);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.SECONDS)).ifEquals().value(ifeq));
    }

    /** unit：ms
     * @see set_ifeq_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifeq_px(String key, T value, T ifeq, long timeout)
    {
        assertIfeqNotNull(ifeq);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.MILLISECONDS)).ifEquals().value(ifeq));
    }

    /**
     * @return Return: If set by this command. 是否被这条命令设置成功
     * @see redisOperations
     * @since argument ifeq since Redis 8.4, Valkey 8.1
     */
    public <T> Boolean set_ifeq_ex(String key, T value, T ifeq, long timeout, TimeUnit timeUnit)
    {
        assertIfeqNotNull(ifeq);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, timeUnit)).ifEquals().value(ifeq));
    }

    /**
     * @see set_ifeq_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifeq_get(String key, T value, T ifeq)
    {
        assertIfeqNotNull(ifeq);
        return (T) opsForValueV4_0().setGet(key, value, setSpec -> setSpec.ifEquals().value(ifeq));
    }

    /** unit：second
     * @see set_ifeq_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifeq_get_ex(String key, T value, T ifeq, long timeout)
    {
        assertIfeqNotNull(ifeq);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.SECONDS)).ifEquals().value(ifeq));
    }

    /** unit：ms
     * @see set_ifeq_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifeq_get_px(String key, T value, T ifeq, long timeout)
    {
        assertIfeqNotNull(ifeq);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.MILLISECONDS)).ifEquals().value(ifeq));
    }

    /**
     * @since argument ifeq since Redis 8.4, Valkey 8.1
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifeq_get_ex(String key, T value, T ifeq, long timeout, TimeUnit timeUnit)
    {
        assertIfeqNotNull(ifeq);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, timeUnit)).ifEquals().value(ifeq));
    }

    private <T> void assertIfeqNotNull(T ifeq)
    {
        requireNotNullPointer(ifeq, () -> "T ifeq must not be null, because null would be serialized to empty string, " +
                "and when key does not exist, if optional argument ifeq is set, Redis will return condition not met." +
                "If you need set ifeq null, you must use the command, set_nx. " +
                "If you need set ifeq \"null\", please use \"null\" string.\n" +
                "T ifeq 不能为 null: 其一 null 会被 serializer 序列化为空字符串；" +
                "其二当 key 不存在时，如果有参数 ifeq，Redis 会直接返回条件失败。" +
                "若需要为 null，则必须使用 set_nx; 若需要为 \"null\" 字符串，请使用 \"null\" 字符串");
    }

    private <T> void assertIfneNotNull(T ifne)
    {
        requireNotNullPointer(ifne, () -> "T ifne must not be null, because null would be serialized to empty string. " +
                "Therefore, it is not equivalent to the command, set_xx. " +
                "If you need set ifne null, you must use the command, set_xx. " +
                "If you need set ifne \"null\", please use \"null\" string.\n" +
                "T ifne 不能为 null: 因为 null 会被 serializer 序列化为空字符串，" +
                "所以跟 set_xx 的效果不同。若需要为 null，则必须使用 set_xx; 若需要为 \"null\" 字符串，请使用 \"null\" 字符串");
    }

    /**
     * @see set_ifne_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifne(String key, T value, T ifne)
    {
        assertIfneNotNull(ifne);
        return opsForValueV4_0().set(key, value, setSpec -> setSpec.ifNotEquals().value(ifne));
    }

    /** unit：second
     * @see set_ifne_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifne_ex(String key, T value, T ifne, long timeout)
    {
        assertIfneNotNull(ifne);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.SECONDS)).ifNotEquals().value(ifne));
    }

    /** unit：ms
     * @see set_ifne_ex(String, T, T, long, TimeUnit)
     */
    public <T> Boolean set_ifne_px(String key, T value, T ifne, long timeout)
    {
        assertIfneNotNull(ifne);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.MILLISECONDS)).ifNotEquals().value(ifne));
    }

    /**
     * @return Return: If set by this command. 是否被这条命令设置成功
     * @see redisOperations
     * @since argument ifne since Redis 8.4, Valkey 8.1
     */
    public <T> Boolean set_ifne_ex(String key, T value, T ifne, long timeout, TimeUnit timeUnit)
    {
        assertIfneNotNull(ifne);
        return opsForValueV4_0().set(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, timeUnit)).ifNotEquals().value(ifne));
    }

    /**
     * @see set_ifne_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifne_get(String key, T value, T ifne)
    {
        assertIfneNotNull(ifne);
        return (T) opsForValueV4_0().setGet(key, value, setSpec -> setSpec.ifNotEquals().value(ifne));
    }

    /** unit：second
     * @see set_ifne_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifne_get_ex(String key, T value, T ifne, long timeout)
    {
        assertIfneNotNull(ifne);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.SECONDS)).ifNotEquals().value(ifne));
    }

    /** unit：ms
     * @see set_ifne_get_ex(String, T, T, long, TimeUnit)
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifne_get_px(String key, T value, T ifne, long timeout)
    {
        assertIfneNotNull(ifne);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, TimeUnit.MILLISECONDS)).ifNotEquals().value(ifne));
    }

    /**
     * @since argument ifne since Redis 8.4, Valkey 8.1
     */
    @SuppressWarnings("unchecked")
    public <T> T set_ifne_get_ex(String key, T value, T ifne, long timeout, TimeUnit timeUnit)
    {
        assertIfneNotNull(ifne);
        return (T) opsForValueV4_0().setGet(key, value, setSpec ->
                setSpec.expiration(Expiration.from(timeout, timeUnit)).ifNotEquals().value(ifne));
    }

    /**
     * @see redisOperations
     */
    public Long incr(String key)
    {
        return redisOperations.opsForValue().increment(key);
    }

    /**
     * @see redisOperations
     */
    public Long incrBy(String key, long delta)
    {
        return redisOperations.opsForValue().increment(key, delta);
    }

    /**
     * @see redisOperations
     */
    public Double incrByFloat(String key, double delta)
    {
        return redisOperations.opsForValue().increment(key, delta);
    }

    /**
     * @since argument get since Redis 6.2
     */
    @SuppressWarnings("unchecked")
    public <T> T setGet(String key, T value)
    {
        return (T) opsForValueV4_1().setGet(key, value);
    }

    public <T> void set(String key, T value)
    {
        redisOperations.opsForValue().set(key, value);
    }

    /**
     * 只有 set, hsetex, msetex 等新命令可以设置 keepttl 参数
     * @since argument keepttl since Redis 6.0
     */
    public <T> void set_keepTtl(String key, T value)
    {
        opsForValueV4_0().set(key, value, Expiration.keepTtl());
    }

    /** unit：second
     * @see set(String, T, long, TimeUnit)
     */
    public <T> void set(String key, T value, long timeout)
    {
        set(key, value, timeout, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see set(String, T, long, TimeUnit)
     */
    public <T> void set_px(String key, T value, long timeout)
    {
        set(key, value, timeout, TimeUnit.MILLISECONDS);
    }

    /** <pre> set [key] [value] ex/px [seconds/ms]
     * Set key, value and expired time interval. set 并设置过期时间间隔</pre>
     * @param timeUnit When timeUnit is null, default is second because of Expiration.from(). 为 null 时，默认为秒
     */
    public <T> void set(String key, T value, long timeout, TimeUnit timeUnit)
    {
        // redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
        opsForValueV4_0().set(key, value, Expiration.from(timeout, timeUnit));
    }

    /** unit：second
     * @see set_exAt(String, T, long, TimeUnit)
     */
    public <T> void set_exAt(String key, T value, long timestamp)
    {
        set_exAt(key, value, timestamp, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see set_exAt(String, T, long, TimeUnit)
     */
    public <T> void set_pxAt(String key, T value, long timestamp)
    {
        set_exAt(key, value, timestamp, TimeUnit.MILLISECONDS);
    }

    /**
     * Set the value of the key and expired time. set 并设置过期时间
     * @param timeUnit When timeUnit is null, default is second because of Expiration.unixTimestamp(). 为 null 时，默认为秒
     * @since argument exat/pxat since Redis 6.2
     */
    public <T> void set_exAt(String key, T value, long timestamp, TimeUnit timeUnit)
    {
        opsForValueV4_0().set(key, value, Expiration.unixTimestamp(timestamp, timeUnit));
    }

    /**
     * @see set_nx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_nx(String key, T value)
    {
        return redisOperations.opsForValue().setIfAbsent(key, value);
    }

    /** unit：second
     * @see set_nx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_nx(String key, T value, long timeout)
    {
        return set_nx(key, value, timeout, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see set_nx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_nx_px(String key, T value, long timeout)
    {
        return set_nx(key, value, timeout, TimeUnit.MILLISECONDS);
    }

    /** <pre> set [key] [value] nx ex/px [seconds/ms]
     * Set the value of the nx key(SetIfPresent) and expired time interval. setnx(setIfPresent) 并设置过期时间间隔</pre>
     * @param timeUnit When timeUnit is null, default is second because of Expiration.from(). 为 null 时，默认为秒
     * @return Return: If set by this command. 是否被这条命令设置成功
     * @see redisOperations
     */
    public <T> Boolean set_nx(String key, T value, long timeout, TimeUnit timeUnit)
    {
        // return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit);
        return opsForValueV4_0().setIfAbsent(key, value, Expiration.from(timeout, timeUnit));
    }

    /**
     * @see set_xx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_xx(String key, T value)
    {
        return redisOperations.opsForValue().setIfPresent(key, value);
    }

    /** unit：second
     * @see set_xx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_xx(String key, T value, long timeout)
    {
        return set_xx(key, value, timeout, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see set_xx(String, T, long, TimeUnit)
     */
    public <T> Boolean set_xx_px(String key, T value, long timeout)
    {
        return set_xx(key, value, timeout, TimeUnit.MILLISECONDS);
    }

    /** <pre> set [key] [value] xx ex/px [seconds/ms]
     * Set the value of the xx key(SetIfAbsent) and expired time interval. setxx(setIfAbsent) 并设置过期时间间隔</pre>
     * @param timeUnit When timeUnit is null, default is second because of Expiration.from(). 为 null 时，默认为秒
     * @return Return: If set by this command. 是否被这条命令设置成功
     * @see redisOperations
     */
    public <T> Boolean set_xx(String key, T value, long timeout, TimeUnit timeUnit)
    {
        // return redisTemplate.opsForValue().setIfPresent(key, value, timeout, timeUnit);
        return opsForValueV4_0().setIfPresent(key, value, Expiration.from(timeout, timeUnit));
    }


    /** 在所有的命令中，除了 persist 命令以外，只有 getex, hgetex, increx 等新命令有 persist 参数
     * @return <pre> If key does not exist or has already been persistent, return false.
     * If key exists and is not persistent, return true.</pre>
     * <pre> key 不存在或已经是 persist 的，返回 false; key 存在且执行命令前不是 persist 的，返回 true</pre>
     * @see redisOperations
     */
    public Boolean persist(String key)
    {
        return redisOperations.persist(key);
        // // When use expire(key, Expiration.persistent(), null),
        // // it would finally call RedisOperations.persist(key), too, rather than the command, expire.
        // // (When use the way below, you would wrongly think that the command, expire, could set the argument, persist.)
        // // 以下方式最终还是调的是 persist 命令，而不是 expire 命令（如果这样写，会误以为 expire 还能设置 persist 参数）
        // return expire(key, Expiration.persistent(), null);
    }

    /** unit：second
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expire(String key, long timeout)
    {
        return expire(key, timeout, TimeUnit.SECONDS, null);
    }

    /** unit：ms
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean pexpire(String key, long timeout)
    {
        return expire(key, timeout, TimeUnit.MILLISECONDS, null);
    }

    /**
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit)
    {
        return expire(key, timeout, timeUnit, null);
    }

    /**
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     * @see expire(String, Expiration, ExpirationOptEnum, boolean)
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit, boolean keyMayNotExist)
    {
        // Expiration.from(timeout, timeUnit) means setting expired time interval. 指设置过期时间间隔
        return expire(key, Expiration.from(timeout, timeUnit), null, keyMayNotExist);
    }

    /** unit：second
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expire(String key, long timeout, ExpirationOptEnum expirationOptEnum)
    {
        return expire(key, timeout, TimeUnit.SECONDS, expirationOptEnum);
    }

    /** unit：ms
     * @see expire(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean pexpire(String key, long timeout, ExpirationOptEnum expirationOptEnum)
    {
        return expire(key, timeout, TimeUnit.MILLISECONDS, expirationOptEnum);
    }

    /**
     * Set expired time interval. 设置过期时间间隔
     * @param timeUnit When timeUnit is null, default is second because of Expiration.from(). 为 null 时，默认为秒
     * @see expire(String, Expiration, ExpirationOptEnum)
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit, ExpirationOptEnum expirationOptEnum)
    {
        // Expiration.from(timeout, timeUnit) means setting expired time interval. 指设置过期时间间隔
        return expire(key, Expiration.from(timeout, timeUnit), expirationOptEnum);
    }

    /** unit：second
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expireAt(String key, long timestamp)
    {
        return expireAt(key, timestamp, TimeUnit.SECONDS, null);
    }

    /** unit：ms
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean pexpireAt(String key, long timestamp)
    {
        return expireAt(key, timestamp, TimeUnit.MILLISECONDS, null);
    }

    /**
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expireAt(String key, long timestamp, TimeUnit timeUnit)
    {
        return expireAt(key, timestamp, timeUnit, null);
    }

    /**
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     * @see expire(String, Expiration, ExpirationOptEnum, boolean)
     */
    public Boolean expireAt(String key, long timestamp, TimeUnit timeUnit, boolean keyMayNotExist)
    {
        // Expiration.unixTimestamp(timestamp, timeUnit) means setting expired time. 指设置过期时间
        return expire(key, Expiration.unixTimestamp(timestamp, timeUnit), null, keyMayNotExist);
    }

    /** unit：second
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean expireAt(String key, long timestamp, ExpirationOptEnum expirationOptEnum)
    {
        return expireAt(key, timestamp, TimeUnit.SECONDS, expirationOptEnum);
    }

    /** unit：ms
     * @see expireAt(String, long, TimeUnit, ExpirationOptEnum)
     */
    public Boolean pexpireAt(String key, long timestamp, ExpirationOptEnum expirationOptEnum)
    {
        return expireAt(key, timestamp, TimeUnit.MILLISECONDS, expirationOptEnum);
    }

    /**
     * Set expired time. 设置过期时间
     * @param timeUnit When timeUnit is null, default is second because of Expiration.unixTimestamp(). 为 null 时，默认为秒
     * @see expire(String, Expiration, ExpirationOptEnum)
     */
    public Boolean expireAt(String key, long timestamp, TimeUnit timeUnit, ExpirationOptEnum expirationOptEnum)
    {
        // Expiration.unixTimestamp(timestamp, timeUnit) means setting expired time. 指设置过期时间
        return expire(key, Expiration.unixTimestamp(timestamp, timeUnit), expirationOptEnum);
    }

    /**
     * Official website documentation: A non-volatile(persist) key is treated as an infinite TTL.
     * 官网文档：一个永不过期的 key 的过期时间为正无穷
     * @param expirationOptEnum is optional. You can choose one of nx/xx/gt/lt. 可选，可设置 nx/xx/gt/lt 中的一个
     * @see redisOperations
     * @since argument nx/xx/gt/lt since Redis 7.0
     */
    private Boolean expire(String key, Expiration expiration, ExpirationOptEnum expirationOptEnum)
    {
        return expire(key, expiration, expirationOptEnum, false);
    }

    /**
     * @param keyMayNotExist If key may not exist, ignore the warning when key doest not exist.
     */
    private Boolean expire(String key, Expiration expiration, ExpirationOptEnum expirationOptEnum, boolean keyMayNotExist)
    {
        ExpirationOptions expirationOptions;
        boolean isOriginalOptionNull = false;

        if (expirationOptEnum == null) {
            expirationOptions = ExpirationOptEnum.ALWAYS.opt;
            isOriginalOptionNull = !expiration.isPersistent();
        } else {
            expirationOptions = expirationOptEnum.opt;
        }
        ExpireChanges.ExpiryChangeState expireChangeState =
                getRedisOperationsV3_4().expire(key, expiration, expirationOptions);

        if (expireChangeState == null) {  // Only if pipeline or transaction, it will reach the next line of code.
            return null;
        } else {
            boolean isOk = expireChangeState.isOk();
            if (!keyMayNotExist && !isOk)
            {
                String msg = "expire(): expireChangeState.isOk() == false, return value={}, key={}";
                Object[] args = new Object[]{expireChangeState.value(), key};

                if (isOriginalOptionNull || !expireChangeState.isSkipped()) {
                    log.warn(msg, args);
                } else {
                    log.debug(msg, args);
                }
            }
            return isOk;
        }
    }


    /** unit：second
     * @see ttl(String, TimeUnit)
     */
    public Long ttl(String key)
    {
        return ttl(key, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see ttl(String, TimeUnit)
     */
    public Long pttl(String key)
    {
        return ttl(key, TimeUnit.MILLISECONDS);
    }

    /**
     * Get expired time interval. 获取过期时间间隔
     * @see redisOperations
     */
    public Long ttl(String key, TimeUnit timeUnit)
    {
        return redisOperations.getExpire(key, timeUnit);
    }

    /** unit：second
     * @see expireTime(String, TimeUnit)
     */
    public Long expireTime(String key)
    {
        return getRedisOperationsV4_1().getExpireTime(key);
    }

    /** unit：ms
     * @see expireTime(String, TimeUnit)
     */
    public Long pexpireTime(String key)
    {
        return expireTime(key, TimeUnit.MILLISECONDS);
    }

    /**
     * Get expired time. 获取过期时间
     * @see redisOperations
     * @since Redis 7.0
     */
    public Long expireTime(String key, TimeUnit timeUnit)
    {
        return getRedisOperationsV4_1().getExpireTime(key, timeUnit);
    }

    /**
     * @see redisOperations
     */
    public Boolean exists(String key)
    {
        return redisOperations.hasKey(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key)
    {
        return (T) redisOperations.opsForValue().get(key);
    }

    /**
     * <pre> When use "double num = get()" instead of getDouble(), if the class type of value is int,
     * it will cause the class-type-mismatch exception. Therefore, it is strongly recommended using getDouble()
     * which used Number.doubleValue() to avoid that exception, when the class type is float or double.
     * The situation, that set a double/float to Redis, but actually it is an integer, is caused by
     * using incr/increx to add 2 floats to integer.</pre>
     * <pre> 当使用 double num = get() 而非 getDouble() 时，一旦存的是 int，会导致抛类型不匹配的异常
     * 所以在类型为 float 或 double 时，强烈推荐使用带 Number.doubleValue() 的 getDouble()，以避免该异常
     * 打算存 double/float，但实际上存的是 int 的情况：若使用 incr/increx 命令将2个 float 相加后变为整数，类型会变为 int</pre>
     */
    public Double getDouble(String key)
    {
        Object valueObj = redisOperations.opsForValue().get(key);
        if (valueObj == null) {
            return null;
        }
        if (redisOperations.getValueSerializer() == RedisSerializer.string()) {
            valueObj = Double.parseDouble((String) valueObj);
        }
        return ((Number) valueObj).doubleValue();
    }


    /**
     * 除了 persist 命令以外的 string 常用命令中，只有 getex 和 increx 这2个命令有 persist 参数
     * @see getEx(String, Expiration)
     */
    public <T> T getEx_persist(String key)
    {
        return getEx(key, Expiration.persistent());
    }

    /** unit：second
     * @see getEx(String, Expiration)
     */
    public <T> T getEx(String key, long timeout)
    {
        return getEx(key, timeout, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see getEx(String, Expiration)
     */
    public <T> T getEx_px(String key, long timeout)
    {
        return getEx(key, timeout, TimeUnit.MILLISECONDS);
    }

    /** getex [key] ex/px [seconds/ms]
     * @see getEx(String, Expiration)
     */
    public <T> T getEx(String key, long timeout, TimeUnit timeUnit)
    {
        return getEx(key, Expiration.from(timeout, timeUnit));
    }

    /**
     * @since Redis 6.2
     */
    @SuppressWarnings("unchecked")
    private <T> T getEx(String key, Expiration expiration)
    {
        return (T) opsForValueV4_0().getAndExpire(key, expiration);
    }

    /** unit：second
     * @see getEx(String, Expiration)
     */
    public <T> T getEx_at(String key, long timeout)
    {
        return getEx_at(key, timeout, TimeUnit.SECONDS);
    }

    /** unit：ms
     * @see getEx(String, Expiration)
     */
    public <T> T getEx_pxAt(String key, long timeout)
    {
        return getEx_at(key, timeout, TimeUnit.MILLISECONDS);
    }

    /** getex [key] exat/pxat [unix-seconds/unix-ms]
     * @see getEx(String, Expiration)
     */
    public <T> T getEx_at(String key, long timestamp, TimeUnit timeUnit)
    {
        return getEx(key, Expiration.unixTimestamp(timestamp, timeUnit));
    }

    /**
     * deprecated since Redis 6.2. Official website documentation：It can be replaced by SET with the GET argument.
     */
    @SuppressWarnings("unchecked")
    public <T> T getSet(String key, T value)
    {
        return (T) redisOperations.opsForValue().getAndSet(key, value);
    }

    /**
     * @since Redis 6.2
     */
    @SuppressWarnings("unchecked")
    public <T> T getDel(String key)
    {
        return (T) redisOperations.opsForValue().getAndDelete(key);
    }

    /**
     * @return <pre> Return: If deleted by this command. (If original does not exist, return false.)
     * The commands, unlink and del, are the same except that the actual removal (remove from dist)
     * of unlinking the key which occupied a lot of space will happen later asynchronously.</pre>
     * <pre> 是否被这条命令删除 (原本就不存在时，返回 false)
     * unlink 跟 del 命令的区别是会异步删除大 key，未立即删除时也不会被 get 到</pre>
     * @see redisOperations
     */
    public Boolean del(String key)
    {
        return redisOperations.unlink(key);
    }

    /**
     * @see del(List<String>)
     */
    public Long del(String... keyArr)
    {
        return del(Arrays.asList(keyArr));
    }

    /**
     * <pre> Delete keys. (The difference between the commands, unlink and del, is that
     * unlink will asynchronously remove the key which occupied a lot of space from dist.)</pre>
     * <pre> 删除多个 key (unlink 跟 del 命令的区别是会异步删除大 key，未立即删除时也不会被 get 到)</pre>
     * @return The amount of deleted key. 被删除的个数
     * @see redisOperations
     */
    public Long del(List<String> keyList)
    {
        return redisOperations.unlink(keyList);
    }

    @Deprecated  // "Keys *" is forbidden in production environment. 生产环境禁止使用 keys *
    public Collection<String> keys(String pattern)
    {
        return redisOperations.keys(pattern);
    }

    /**
     * Execute pipeline.
     * @param operationsConsumer <pre> The commands in the code block of operationsConsumer will return null,
     * so do not handle the return value here.</pre>
     *                           <pre> 在这里调用读/写的方法，返回值不在 consumer 中返回(会返回 null)
     * 所以不要接收 consumer 中的返回值</pre>
     * @return <pre> The list result will be returned by redisService.executePipelined() in order.</pre>
     * <pre> 按调用顺序返回 Redis 返回值(只能在这获取返回值)</pre>
     */
    public List<Object> executePipelined(Consumer<RedisOperations<String, Object>> operationsConsumer)
    {
        return redisOperations.executePipelined(new SessionCallback<>()
        {
            @Override
            @SuppressWarnings("unchecked")
            public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException
            {
                operationsConsumer.accept((RedisOperations<String, Object>) operations);
                return null;  // Do NOT update the line of code. 这行代码不要修改
            }
        });
    }
}
