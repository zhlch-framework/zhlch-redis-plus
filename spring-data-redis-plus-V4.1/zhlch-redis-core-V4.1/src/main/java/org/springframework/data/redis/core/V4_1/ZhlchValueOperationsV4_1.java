package org.springframework.data.redis.core.V4_1;

import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_1;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrExSpec;
import org.springframework.data.redis.core.V4_x.increx.ZhlchIncrexValue;
import org.springframework.data.redis.core.ValueOperations;

import java.util.function.Consumer;

/**
 * @author zhlch
 * @date 2026/11/21
 * @see ZhlchRedisStringCommandsV4_1
 */
public interface ZhlchValueOperationsV4_1<K, V> extends ValueOperations<K, V>
{
    /**
     * increx [key] is equivalent to "incr by 1". 相当于 byint 1
     */
    ZhlchIncrexValue<Integer> incrEx(@NonNull K key);

    /**
     * increx [key] byint [delta]
     */
    ZhlchIncrexValue<Integer> incrEx(@NonNull K key, int delta);

    /**
     * increx [key] (byint [delta]) (lbound [lb]) (ubound [ub]) (saturate) (ex/px/exat/pxat/persist) (enx)
     */
    ZhlchIncrexValue<Integer> incrEx(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Integer>> incrExSpec);

    /**
     * @see incrEx(K)
     */
    ZhlchIncrexValue<Long> incrExByLong(@NonNull K key);

    /**
     * @see incrEx(K, int)
     */
    ZhlchIncrexValue<Long> incrExByLong(@NonNull K key, long delta);

    /**
     * @see incrEx(K, Consumer)
     */
    ZhlchIncrexValue<Long> incrExByLong(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Long>> incrExSpec);

    /**
     * increx [key] byfloat [delta]
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    ZhlchIncrexValue<Double> incrExByDouble(@NonNull K key, double delta);

    /**
     * increx [key] (byfloat [delta]) (lbound [lb]) (ubound [ub]) (saturate) (ex/px/exat/pxat/persist) (enx)
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    ZhlchIncrexValue<Double> incrExByDouble(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Double>> incrExSpec);

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @see incrExByDouble(K, double)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    ZhlchIncrexValue<Float> incrExByFloat(@NonNull K key, float delta);

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @see incrExByDouble(K, Consumer)
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    ZhlchIncrexValue<Float> incrExByFloat(@NonNull K key, @NonNull Consumer<ZhlchIncrExSpec<Float>> incrExSpec);

    /**
     * Get first, then set. 先 get 后 set
     */
    @Nullable
    V setGet(@NonNull K key, @NonNull V value);
}
