package org.springframework.data.redis.core.V3_4;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV3_4;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV3_4;
import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;
import org.springframework.data.redis.core.V3_4.expire.ExpireChanges;
import org.springframework.data.redis.core.V4_0.ZhlchRedisTemplateV4_0;
import org.springframework.data.redis.core.types.Expiration;

import java.util.function.Function;

/**
 * <pre> The return operations contain 1 command
 * that have not implemented by spring-data-redis 3.4.x.</pre>
 * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
 * <ol>
 *      <li>(p)expire(at) with argument, gt/lt</li>
 * </ol>
 * @author zhlch
 * @date 2026/12/8
 * @see ZhlchRedisKeyCommandsV3_4
 * @see ZhlchRedisStringCommandsV3_4
 */
@Slf4j
public class ZhlchRedisTemplateV3_4<K, V> extends ZhlchRedisTemplateV4_0<K, V>
{
    private final ZhlchDefaultValueOperationsV3_4<K, V> zhlchValueOps;

    public ZhlchRedisTemplateV3_4(ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(args);
        zhlchValueOps = new ZhlchDefaultValueOperationsV3_4<>(this, args);
    }

    @Override
    public @Nullable ExpireChanges.ExpiryChangeState expire(@NonNull K key, @NonNull Expiration expiration,
                                                            @NonNull ExpirationOptions options)
    {
        byte[] rawKey = rawKey(key);
        Boolean raw = doWithKeys(connection ->
                connection.applyExpirationV3_4(rawKey, expiration, options));

        return raw != null ? ExpireChanges.ExpiryChangeState.of(raw) : null;
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the indirect parent class,
     * that method is private, and cannot be called by the indirect subclasses.</pre>
     * <pre> 添加原因：间接父类的方法是 private 的，间接子类无法直接调用</pre>
     */
    private <T> T doWithKeys(@NonNull Function<ZhlchRedisKeyCommandsV3_4, T> action)
    {
        return doWithKey(connection -> action.apply((ZhlchRedisKeyCommandsV3_4) connection));
    }

    @Override
    public ZhlchDefaultValueOperationsV3_4<K, V> opsForValue()
    {
        return zhlchValueOps;
    }
}
