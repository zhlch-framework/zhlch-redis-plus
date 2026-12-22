package org.springframework.data.redis.core.V4_0;

import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_0;
import org.springframework.data.redis.core.V4_0.set_if.SetSpec;
import org.springframework.data.redis.core.V4_1.ZhlchValueOperationsV4_1;
import org.springframework.data.redis.core.types.Expiration;

import java.util.function.Consumer;

/**
 * @author zhlch
 * @date 2026/12/3
 * @see ZhlchRedisStringCommandsV4_0
 */
public interface ZhlchValueOperationsV4_0<K, V> extends ZhlchValueOperationsV4_1<K, V>
{
    /**
     * set (nx/xx/ifeq/ifne) (ex/exat/px/pxat/keepttl)
     */
    @Nullable
    Boolean set(@NonNull K key, @NonNull V value, @NonNull Consumer<SetSpec<K, V>> setConsumer);

    /**
     * set (nx/xx/ifeq/ifne) get (ex/exat/px/pxat/keepttl)
     */
    @Nullable
    V setGet(@NonNull K key, @NonNull V value, @NonNull Consumer<SetSpec<K, V>> setConsumer);

    /**
     * set (ex/exat/px/pxat/keepttl)
     */
    void set(@NonNull K key, @NonNull V value, @NonNull Expiration expiration);

    /**
     * set nx (ex/exat/px/pxat/keepttl)
     */
    Boolean setIfAbsent(@NonNull K key, @NonNull V value, @NonNull Expiration expiration);

    /**
     * set xx (ex/exat/px/pxat/keepttl)
     */
    Boolean setIfPresent(@NonNull K key, @NonNull V value, @NonNull Expiration expiration);

    /**
     * getex ex/exat/px/pxat/persist
     */
    @Nullable V getAndExpire(@NonNull K key, @NonNull Expiration expiration);
}
