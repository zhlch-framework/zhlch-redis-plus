package org.springframework.data.redis.core.V4_1;

import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV4_1;
import org.springframework.data.redis.core.RedisOperations;

import java.util.concurrent.TimeUnit;

/**
 * @author zhlch
 * @date 2026/11/17
 * @see ZhlchRedisTemplateV4_1
 * @see ZhlchRedisKeyCommandsV4_1
 */
public interface ZhlchRedisOperationsV4_1<K, V> extends RedisOperations<K, V>
{
    /**
     * <pre> Get expired time. Unit: second. (The Redis command is expiretime)</pre>
     * <pre> 获取过期时间，单位：秒 (执行的 Redis 命令为 expiretime)</pre>
     */
    Long getExpireTime(@NonNull K key);

    /**
     * <pre> Get expired time. (It will convert the time unit to ms first,
     * and then, executes the Redis command, pexpiretime.)</pre>
     * <pre> 获取过期时间 (会先将时间单位转换为毫秒，再执行 Redis 命令 pexpiretime)</pre>
     */
    Long getExpireTime(@NonNull K key, @NonNull TimeUnit timeUnit);

    /**
     * <pre> The return operations contain a number of commands
     * that have not implemented by spring-data-redis 4.2.0.</pre>
     * <pre> 返回中含有 spring-data-redis 4.2.0 中未实现的方法：</pre>
     * <ol>
     *      <li>increx (Include arguments, byint/byfloat lbound ubound saturate ex/px/exat/pxat/persist enx.)</li>
     *      <li>setGet(key, value) without any other argument 无其他参数选项</li>
     * </ol>
     * @return ZhlchValueOperationsV4_1 is the subinterface of ValueOperations.
     */
    ZhlchValueOperationsV4_1<K, V> opsForValue();
}
