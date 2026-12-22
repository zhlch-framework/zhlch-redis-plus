package org.springframework.data.redis.core.V4_0;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_0;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.V4_0.set_if.DefaultSetSpec;
import org.springframework.data.redis.core.V4_0.set_if.SetCondition;
import org.springframework.data.redis.core.V4_0.set_if.SetSpec;
import org.springframework.data.redis.core.V4_1.ZhlchDefaultValueOperationsV4_1;
import org.springframework.data.redis.core.types.Expiration;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @date 2026/12/3
 * @see ZhlchRedisStringCommandsV4_0
 */
public class ZhlchDefaultValueOperationsV4_0<K, V> extends ZhlchDefaultValueOperationsV4_1<K, V>
{
    protected ZhlchDefaultValueOperationsV4_0(@NonNull RedisTemplate<K, V> template,
                                              ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(template, args);
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public @Nullable Boolean set(@NonNull K key, @NonNull V value, @NonNull Consumer<SetSpec<K, V>> setConsumer)
    {
        DefaultSetSpec<K, V> builder = new DefaultSetSpec<>();
        setConsumer.accept(builder);
        SetCondition condition = builder.toSetCondition(this::rawValue);

        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);

        return executes(connection ->
                connection.set(rawKey, rawValue, condition, builder.getExpiration()));
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public @Nullable V setGet(@NonNull K key, @NonNull V value, @NonNull Consumer<SetSpec<K, V>> setConsumer)
    {
        DefaultSetSpec<K, V> builder = new DefaultSetSpec<>();
        setConsumer.accept(builder);
        SetCondition condition = builder.toSetCondition(this::rawValue);

        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);

        return executeValueDeserializing(key, connection ->
                connection.setGet(rawKey, rawValue, condition, builder.getExpiration()));
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public void set(@NonNull K key, @NonNull V value, @NonNull Expiration expiration)
    {
        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);
        executes(connection ->
                connection.set(rawKey, rawValue, SetCondition.upsert(), expiration));
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public Boolean setIfAbsent(@NonNull K key, @NonNull V value, @NonNull Expiration expiration)
    {
        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);
        return executes(connection ->
                connection.set(rawKey, rawValue, SetCondition.ifAbsent(), expiration));
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public Boolean setIfPresent(@NonNull K key, @NonNull V value, @NonNull Expiration expiration)
    {
        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);
        return executes(connection ->
                connection.set(rawKey, rawValue, SetCondition.ifPresent(), expiration));
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public @Nullable V getAndExpire(@NonNull K key, @NonNull Expiration expiration)
    {
        byte[] rawKey = rawKey(key);
        return executeValueDeserializing(key, connection ->
                connection.getEx(rawKey, expiration));
    }

    private V executeValueDeserializing(@NonNull K key, @NonNull Function<ZhlchRedisStringCommandsV4_0, byte[]> callback)
    {
        return executeValueDeserializingStringCommands(key, connection ->
                callback.apply((ZhlchRedisStringCommandsV4_0) connection));
    }

    private <R> @Nullable R executes(@NonNull Function<ZhlchRedisStringCommandsV4_0, R> callback)
    {
        return execute(connection ->
                callback.apply((ZhlchRedisStringCommandsV4_0) connection));
    }
}
