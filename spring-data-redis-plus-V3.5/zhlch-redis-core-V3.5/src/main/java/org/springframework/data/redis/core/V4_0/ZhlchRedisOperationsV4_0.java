package org.springframework.data.redis.core.V4_0;

import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV4_0;
import org.springframework.data.redis.core.V4_0.delex_if.DeleteSpec;
import org.springframework.data.redis.core.V4_1.ZhlchRedisOperationsV4_1;

import java.util.function.Consumer;

/**
 * @author zhlch
 * @date 2026/12/3
 * @see ZhlchRedisTemplateV4_0
 * @see ZhlchRedisKeyCommandsV4_0
 */
public interface ZhlchRedisOperationsV4_0<K, V> extends ZhlchRedisOperationsV4_1<K, V>
{
    /**
     * delex ifeq/ifne
     */
    Boolean delete(@NonNull K key, @NonNull Consumer<DeleteSpec<K, V>> deleteConsumer);

    /**
     * <pre> The return operations contain 2 commands
     * that have not implemented by spring-data-redis 4.0.x.</pre>
     * <pre> 返回中含有 spring-data-redis 4.0.x 中未实现的方法：</pre>
     * <ol>
     *      <li>set ifeq/ifne keepttl</li>
     *      <li>set get</li>
     *      <li>set, getex with argument, exat/pxat. (Original only has argument, ex/px.)
     *      set, getex 设置过期时间 (原来只能设置过期时间间隔)</li>
     * </ol>
     * @return ZhlchValueOperationsV4_0 is the indirect subinterface of ValueOperations.
     */
    ZhlchValueOperationsV4_0<K, V> opsForValue();
}
