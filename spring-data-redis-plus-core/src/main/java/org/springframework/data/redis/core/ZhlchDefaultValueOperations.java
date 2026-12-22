package org.springframework.data.redis.core;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import lombok.NonNull;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.V3_4.ZhlchValueOperationsV3_4;
import org.springframework.data.redis.core.V4_0.ZhlchValueOperationsV4_0;
import org.springframework.data.redis.core.V4_1.ZhlchValueOperationsV4_1;
import org.springframework.util.Assert;

import java.util.function.Function;

/**
 * <pre> The reason of putting this class in this directory is that
 * the parent class, DefaultValueOperations, is package-private, and cannot be inherited outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：父类 DefaultValueOperations 是 package-private 的，无法在本文件夹外继承</pre>
 * @author zhlch
 * @date 2026/12/6
 */
public class ZhlchDefaultValueOperations<K, V> extends DefaultValueOperations<K, V> implements ZhlchValueOperations<K, V>,
        ZhlchValueOperationsV4_1<K, V>, ZhlchValueOperationsV4_0<K, V>, ZhlchValueOperationsV3_4<K, V>
{
    protected final Integer doubleDecimalPlaces;

    public ZhlchDefaultValueOperations(@NonNull RedisTemplate<K, V> template,
                                       ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(template);
        doubleDecimalPlaces = args.doubleDecimalPlaces();
        if (doubleDecimalPlaces != null) {
            Assert.isTrue(doubleDecimalPlaces > 0 && doubleDecimalPlaces <= 15,
                    String.format("doubleDecimalPlaces=%s 必须大于0且小于等于15! ", doubleDecimalPlaces));
        }
    }

    /**
     * <pre> The reason of adding this method is that the inner class, ValueDeserializingRedisCallback, of parent class
     * is package-private, and cannot be called by the indirect subclasses outside this directory.</pre>
     * <pre> 添加原因：父类的方法内部类 ValueDeserializingRedisCallback 是 package-private 的，间接子类无法直接调用</pre>
     */
    protected V executeValueDeserializingStringCommands(
            @NonNull K key, @NonNull Function<RedisStringCommands, byte[]> callback)
    {
        return execute(new ValueDeserializingRedisCallback(key)
        {
            @Override
            protected byte[] inRedis(byte[] rawKey, RedisConnection connection)
            {
                return callback.apply(connection.stringCommands());
            }
        });
    }

    /**
     * <pre> The reason of adding this method is although there is a similar method in the parent class,
     * that method is package-private, and cannot be called by the indirect subclasses outside this directory.</pre>
     * <pre> 添加原因：父类的方法是 package-private 的，间接子类无法直接调用</pre>
     */
    protected <R> R execute(@NonNull Function<RedisStringCommands, R> callback)
    {
        return super.execute(connection -> callback.apply(connection.stringCommands()));
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the parent class,
     * that method is package-private, and cannot be called by the indirect subclasses outside this directory.</pre>
     * <pre> 添加原因：父类的方法是 package-private 的，间接子类无法直接调用</pre>
     */
    @Override
    protected byte[] rawKey(Object key)
    {
        return super.rawKey(key);
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the parent class,
     * that method is package-private, and cannot be called by the indirect subclasses outside this directory.</pre>
     * <pre> 添加原因：父类的方法是 package-private 的，间接子类无法直接调用</pre>
     */
    @Override
    protected byte[] rawValue(Object value)
    {
        return super.rawValue(value);
    }
}
