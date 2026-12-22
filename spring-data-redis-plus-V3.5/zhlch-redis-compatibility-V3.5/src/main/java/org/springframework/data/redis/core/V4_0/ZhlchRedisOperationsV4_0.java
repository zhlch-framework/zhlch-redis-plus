package org.springframework.data.redis.core.V4_0;

import org.springframework.data.redis.core.RedisOperations;

/**
 * @author zhlch
 * @date 2026/12/3
 * see ZhlchRedisTemplateV4_0
 * see ZhlchRedisKeyCommandsV4_0
 */
public interface ZhlchRedisOperationsV4_0<K, V> extends RedisOperations<K, V>
{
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
     */
    ZhlchValueOperationsV4_0<K, V> opsForValue();
}
