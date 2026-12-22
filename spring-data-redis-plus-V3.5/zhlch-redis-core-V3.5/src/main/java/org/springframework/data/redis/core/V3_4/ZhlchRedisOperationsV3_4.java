package org.springframework.data.redis.core.V3_4;

import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV3_4;
import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;
import org.springframework.data.redis.core.V3_4.expire.ExpireChanges;
import org.springframework.data.redis.core.V4_0.ZhlchRedisOperationsV4_0;
import org.springframework.data.redis.core.V4_0.ZhlchRedisTemplateV4_0;
import org.springframework.data.redis.core.types.Expiration;

/**
 * @author zhlch
 * @date 2026/12/8
 * @see ZhlchRedisTemplateV3_4
 * @see ZhlchRedisKeyCommandsV3_4
 */
public interface ZhlchRedisOperationsV3_4<K, V> extends ZhlchRedisOperationsV4_0<K, V>
{
    /**
     * expire/expireAt/pexpire/pexpireAt [key] [seconds/unix-time-sec] (nx/xx/gt/lt)
     * @param options You can choose one of nx/xx/gt/lt. 可选，可设置 nx/xx/gt/lt 中的一个
     */
    @Nullable
    ExpireChanges.ExpiryChangeState expire(@NonNull K key, @NonNull Expiration expiration, @NonNull ExpirationOptions options);

    /**
     * <pre> The return operations contain 0 commands
     * that have not implemented by spring-data-redis 3.4.x.</pre>
     * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
     * <ol>
     *      <li></li>
     * </ol>
     * @return ZhlchValueOperationsV3_4 is the indirect subinterface of ValueOperations.
     */
    ZhlchValueOperationsV3_4<K, V> opsForValue();
}
