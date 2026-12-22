package org.springframework.data.redis.core.V4_x.increx;

import jakarta.annotation.Nullable;
import org.springframework.data.redis.core.types.Expiration;

/**
 * @author zhlch
 * @date 2026/11/26
 */
public interface ZhlchIncrExSpec<V extends Number>
{
    /**
     * Without any argument is equivalent to "incr by 1". 不加任何参数 (默认 incr by 1)
     */
    ZhlchIncrExSpec<V> always();

    /**
     * @param delta can be negative. When delta is null, default is 1. delta 可以为负数。当 delta 为 null 时，默认为1
     */
    ZhlchIncrExSpec<V> incrBy(V delta);

    /**
     * @param lbound Null lbound means no lower bound limit. 为 null 时，不设置下限
     * @param ubound Null ubound means no upper bound limit. 为 null 时，不设置上限
     * @param saturate True means:
     * <ol>
     *      <li>When old value + delta < lbound, increment = lbound - old value.</li>
     *      <li>When old value + delta > ubound, increment = ubound - old value.</li>
     * </ol><pre>
     * If saturate is true and enx is false, expiration will be set anyway,
     * even when increment is 0, which means out of bound.
     * Unless, after executed command, key does not exist.
     * This can only be happened when key did not exist before execute command,
     * increment is 0 and saturate is false.</pre>
     */
    ZhlchIncrExSpec<V> bounds(@Nullable V lbound, @Nullable V ubound, boolean saturate);

    /**
     * @param enx <pre> This argument is unrelated to value increment, and only related to expired time.
     * True means only if key does not have expired time, set (expired time/expired time interval)</pre>
     *            <pre> enx 这个参数选项跟需要 incr 的值的变化无关，只跟过期时间有关
     * true 指只有在 key 不存在过期时间时，才设置(过期时间/过期时间间隔)</pre>
     */
    ZhlchIncrExSpec<V> expiration(Expiration expiration, boolean enx);

    /**
     * <pre> The argument means no expired time. (Cannot use both "persist" and "enx".)</pre>
     * <pre> 永不过期 (persist 不能和 enx 一起用，Redis 会报语法错误)</pre>
     */
    ZhlchIncrExSpec<V> persist();
}
