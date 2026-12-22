package org.springframework.data.redis.core.V4_0;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV4_0;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_0;
import org.springframework.data.redis.core.V4_0.delex_if.DefaultDeleteSpec;
import org.springframework.data.redis.core.V4_0.delex_if.DeleteSpec;
import org.springframework.data.redis.core.V4_1.ZhlchRedisTemplateV4_1;

import java.util.function.Consumer;
import java.util.function.Function;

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
 * @author zhlch
 * @date 2026/12/3
 * @see ZhlchRedisKeyCommandsV4_0
 * @see ZhlchRedisStringCommandsV4_0
 */
@Slf4j
public class ZhlchRedisTemplateV4_0<K, V> extends ZhlchRedisTemplateV4_1<K, V>
{
    private final ZhlchDefaultValueOperationsV4_0<K, V> zhlchValueOps;

    public ZhlchRedisTemplateV4_0(ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(args);
        zhlchValueOps = new ZhlchDefaultValueOperationsV4_0<>(this, args);
    }

    /**
     * from spring-boot-redis 4.1
     */
    @Override
    public Boolean delete(@NonNull K key, @NonNull Consumer<DeleteSpec<K, V>> deleteConsumer)
    {
        DefaultDeleteSpec<K, V> builder = new DefaultDeleteSpec<>();
        deleteConsumer.accept(builder);
        CompareCondition compareCondition = builder.toCompareCondition(this::rawValue);

        if (compareCondition == null) {
            return delete(key);
        }

        byte[] rawKey = rawKey(key);
        return doWithKeys(connection -> connection.delex(rawKey, compareCondition));
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the indirect parent class,
     * that method is private, and cannot be called by the indirect subclasses.</pre>
     * <pre> 添加原因：间接父类的方法是 private 的，间接子类无法直接调用</pre>
     */
    private <T> T doWithKeys(@NonNull Function<ZhlchRedisKeyCommandsV4_0, T> action)
    {
        return doWithKey(connection -> action.apply((ZhlchRedisKeyCommandsV4_0) connection));
    }

    @Override
    public ZhlchDefaultValueOperationsV4_0<K, V> opsForValue()
    {
        return zhlchValueOps;
    }
}
