package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.IncrexArgs;
import io.lettuce.core.IncrexFloatArgs;
import io.lettuce.core.IncrexValue;
import io.lettuce.core.api.async.RedisStringAsyncCommands;
import lombok.NonNull;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain a number of commands
 * that have not implemented by spring-data-redis 4.2.0.</pre>
 * <pre> 返回中含有 spring-data-redis 4.2.0 中未实现的方法：</pre>
 * <ol>
 *      <li>increx (Include arguments, byint/byfloat lbound ubound saturate ex/px/exat/pxat/persist enx.)</li>
 *      <li>setGet(key, value) without any other argument 无其他参数选项</li>
 * </ol>
 * @author zhlch
 * @date 2026/11/21
 */
public interface ZhlchRedisStringCommandsV4_1 extends ZhlchRedisStringCommands
{
    /**
     * "increx [key]" is equivalent to "incr by 1". 相当于 byint 1
     */
    default IncrexValue<Long> increx(@NonNull byte[] key)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::increx, key);
    }

    /**
     * increx [key] byint [delta]
     */
    default IncrexValue<Long> increx(@NonNull byte[] key, long delta)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::increx, key, delta, new IncrexArgs());
    }

    /**
     * <pre> increx [key] (byint [delta]) (lbound [lb]) (ubound [ub]) (saturate) (ex/px/exat/pxat/persist) (enx)</pre>
     * 将参数的顺序变为 (increxArgs, delta) 是因为调用方需要在生成 increxArgs 的同时生成默认的 delta，所以 increxArgs 先 delta 后
     */
    default IncrexValue<Long> increx(@NonNull byte[] key, @NonNull IncrexArgs increxArgs, long delta)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::increx, key, delta, increxArgs);
    }

    /**
     * increx [key] byfloat [delta]
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    default IncrexValue<Double> increx(@NonNull byte[] key, double delta)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::increx, key, delta, new IncrexFloatArgs());
    }

    /**
     * <pre> increx [key] (byfloat [delta]) (lbound [lb]) (ubound [ub]) (saturate) (ex/px/exat/pxat/persist) (enx)</pre>
     * 将参数的顺序变为 (increxArgs, delta) 是因为调用方需要在生成 increxArgs 的同时生成默认的 delta，所以 increxArgs 先 delta 后
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    default IncrexValue<Double> increx(@NonNull byte[] key, @NonNull IncrexFloatArgs increxArgs, double delta)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::increx, key, delta, increxArgs);
    }

    /**
     * Get first, then set. 先 get 后 set
     */
    default byte[] setGet(@NonNull byte[] key, @NonNull byte[] value)
    {
        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::setGet, key, value);
    }
}
