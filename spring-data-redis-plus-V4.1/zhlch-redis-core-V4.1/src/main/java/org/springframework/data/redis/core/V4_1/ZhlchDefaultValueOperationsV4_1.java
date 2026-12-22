package org.springframework.data.redis.core.V4_1;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import io.lettuce.core.IncrexValue;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_1;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.V4_x.increx.ZhlchDefaultIncrExSpec;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrExSpec;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrexValue;
import org.springframework.data.redis.core.ZhlchDefaultValueOperations;

import java.util.function.Consumer;
import java.util.function.Function;

import static com.zhlch.util.NumUtil.round;

/**
 * @author zhlch
 * @date 2026/11/21
 * @see ZhlchRedisStringCommandsV4_1
 */
public class ZhlchDefaultValueOperationsV4_1<K, V> extends ZhlchDefaultValueOperations<K, V>
{
    protected ZhlchDefaultValueOperationsV4_1(@NonNull RedisTemplate<K, V> template,
                                              ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(template, args);
    }

    @Override
    public ZhlchIncrexValue<Integer> incrEx(@NonNull K key)
    {
        byte[] rawKey = rawKey(key);
        IncrexValue<Long> increxValue = executes(connection -> connection.increx(rawKey));
        return ZhlchIncrexValue.genricLongToInt(increxValue, 1);
    }

    @Override
    public ZhlchIncrexValue<Integer> incrEx(@NonNull K key, int delta)
    {
        byte[] rawKey = rawKey(key);
        IncrexValue<Long> increxValue = executes(connection -> connection.increx(rawKey, delta));
        return ZhlchIncrexValue.genricLongToInt(increxValue, delta);
    }

    @Override
    public ZhlchIncrexValue<Integer> incrEx(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Integer>> incrExSpec)
    {
        ZhlchDefaultIncrExSpec<Integer> zhlchIncrExSpec = new ZhlchDefaultIncrExSpec<>();
        incrExSpec.accept(zhlchIncrExSpec);
        byte[] rawKey = rawKey(key);

        IncrexValue<Long> increxValue = executes(connection -> connection.increx(
                rawKey, zhlchIncrExSpec.toIncrexArgs(Integer.class), zhlchIncrExSpec.getLongDelta()
        ));
        return ZhlchIncrexValue.genricLongToInt(increxValue, zhlchIncrExSpec);
    }

    @Override
    public ZhlchIncrexValue<Long> incrExByLong(@NonNull K key)
    {
        byte[] rawKey = rawKey(key);
        IncrexValue<Long> increxValue = executes(connection -> connection.increx(rawKey));
        return new ZhlchIncrexValue<>(increxValue, 1L, null, null);
    }

    @Override
    public ZhlchIncrexValue<Long> incrExByLong(@NonNull K key, long delta)
    {
        byte[] rawKey = rawKey(key);
        IncrexValue<Long> increxValue = executes(connection -> connection.increx(rawKey, delta));
        return new ZhlchIncrexValue<>(increxValue, delta, null, null);
    }

    @Override
    public ZhlchIncrexValue<Long> incrExByLong(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Long>> incrExSpec)
    {
        ZhlchDefaultIncrExSpec<Long> zhlchIncrExSpec = new ZhlchDefaultIncrExSpec<>();
        incrExSpec.accept(zhlchIncrExSpec);
        byte[] rawKey = rawKey(key);

        IncrexValue<Long> increxValue = executes(connection -> connection.increx(
                rawKey, zhlchIncrExSpec.toIncrexArgs(Long.class), zhlchIncrExSpec.getLongDelta()
        ));
        return new ZhlchIncrexValue<>(increxValue, zhlchIncrExSpec);
    }

    /**
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Override
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(@NonNull K key, double delta)
    {
        byte[] rawKey = rawKey(key);
        if (super.doubleDecimalPlaces != null) {
            delta = round(delta, super.doubleDecimalPlaces);
        }
        double finalDelta = delta;
        IncrexValue<Double> increxValue = executes(connection
                -> connection.increx(rawKey, finalDelta));
        return new ZhlchIncrexValue<>(increxValue, delta, null, null);
    }

    /**
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Override
    @Deprecated
    public ZhlchIncrexValue<Double> incrExByDouble(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Double>> incrExSpec)
    {
        ZhlchDefaultIncrExSpec<Double> zhlchIncrExSpec = new ZhlchDefaultIncrExSpec<>(super.doubleDecimalPlaces);
        incrExSpec.accept(zhlchIncrExSpec);
        byte[] rawKey = rawKey(key);

        IncrexValue<Double> increxValue = executes(connection -> connection.increx(
                rawKey, zhlchIncrExSpec.toIncrexFloatArgs(Double.class), zhlchIncrExSpec.getDoubleDelta()
        ));
        return new ZhlchIncrexValue<>(increxValue, zhlchIncrExSpec);
    }

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Override
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(@NonNull K key, float delta)
    {
        byte[] rawKey = rawKey(key);
        IncrexValue<Double> increxValue = executes(connection -> connection.increx(rawKey,
                // Calling round() is to avoid the inaccuracy of float to double. Because the sufficient places of float
                // is only 6-7, Zhlch decides to round the float, delta, to 2 decimal places.
                round(delta, 2)  // 避免 float to double 的误差 (因为 float 有效位数只有6-7位，所以设定死只保留2位小数)
        ));
        return ZhlchIncrexValue.genricDoubleToFloat(increxValue, delta);
    }

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Override
    @Deprecated
    public ZhlchIncrexValue<Float> incrExByFloat(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Float>> incrExSpec)
    {
        ZhlchDefaultIncrExSpec<Float> zhlchIncrExSpec = new ZhlchDefaultIncrExSpec<>();
        incrExSpec.accept(zhlchIncrExSpec);
        byte[] rawKey = rawKey(key);

        IncrexValue<Double> increxValue = executes(connection -> connection.increx(
                rawKey, zhlchIncrExSpec.toIncrexFloatArgs(Float.class), zhlchIncrExSpec.getDoubleDelta()
        ));
        return ZhlchIncrexValue.genricDoubleToFloat(increxValue, zhlchIncrExSpec);
    }

    @Override
    public @Nullable V setGet(@NonNull K key, @NonNull V value)
    {
        byte[] rawKey = rawKey(key);
        byte[] rawValue = rawValue(value);
        return executeValueDeserializing(key, connection -> connection.setGet(rawKey, rawValue));
    }

    private V executeValueDeserializing(@NonNull K key, @NonNull Function<ZhlchRedisStringCommandsV4_1, byte[]> callback)
    {
        return executeValueDeserializingStringCommands(key, connection ->
                callback.apply((ZhlchRedisStringCommandsV4_1) connection));
    }

    private <R> R executes(@NonNull Function<ZhlchRedisStringCommandsV4_1, R> callback)
    {
        return execute(connection ->
                callback.apply((ZhlchRedisStringCommandsV4_1) connection));
    }
}
