package org.springframework.data.redis.core.V4_1;

import org.springframework.data.redis.core.RedisOperations;

/**
 * @author zhlch
 * @date 2026/12/7
 * see ZhlchRedisTemplateV4_1
 * see ZhlchRedisKeyCommandsV4_1
 */
public interface ZhlchRedisOperationsV4_1<K, V> extends RedisOperations<K, V>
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
     */
    ZhlchValueOperationsV4_1<K, V> opsForValue();
}
