package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.api.async.RedisKeyAsyncCommands;
import lombok.NonNull;
import org.springframework.data.redis.core.V4_0.CompareCondition;
import org.springframework.data.redis.core.V4_0.CompareCondition.ComparisonOperator;

import java.util.function.Function;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain 1 command
 * that have not implemented by spring-data-redis 4.0.x.</pre>
 * <pre> 返回中含有 spring-data-redis 4.0.x 中未实现的方法：</pre>
 * <ol>
 *      <li>delex ifeq/ifne</li>
 * </ol>
 * from spring-boot-redis 4.1
 * @date 2026/12/3
 */
public interface ZhlchRedisKeyCommandsV4_0 extends ZhlchRedisKeyCommandsV4_1
{
    /**
     * delex ifeq/ifne
     */
    default Boolean delex(@NonNull byte[] key, @NonNull CompareCondition condition)
    {
        return getLettuceConnection().invoke().from(RedisKeyAsyncCommands::delex, key, toCompareCondition(condition))
                .get(LettuceConverters::toBoolean);
    }

    /**
     * from spring-boot-redis 4.1 LettuceConverters
     */
    default io.lettuce.core.CompareCondition<byte[]> toCompareCondition(CompareCondition condition)
    {
        return toCompareCondition(condition, Function.identity());
    }

    /**
     * Converts a given {@link io.lettuce.core.CompareCondition} to the according {@code DELEX} command argument.
     * (from spring-boot-redis 4.1 LettuceConverters)
     * @param condition must not be {@literal null}.
     * @since 4.1
     */
    static <T> io.lettuce.core.CompareCondition<T> toCompareCondition(
            CompareCondition condition, Function<byte[], T> valueConverter)
    {
        return switch (condition.getComparison())
        {
            case DIGEST -> condition.getOperator() == ComparisonOperator.EQUALS
                    ? io.lettuce.core.CompareCondition.digestEq(condition.getValue().toString())
                    : io.lettuce.core.CompareCondition.digestNe(condition.getValue().toString());
            case VALUE -> condition.getOperator() == ComparisonOperator.EQUALS
                    ? io.lettuce.core.CompareCondition.valueEq(valueConverter.apply(condition.getValue().asBytes()))
                    : io.lettuce.core.CompareCondition.valueNe(valueConverter.apply(condition.getValue().asBytes()));
        };
    }
}
