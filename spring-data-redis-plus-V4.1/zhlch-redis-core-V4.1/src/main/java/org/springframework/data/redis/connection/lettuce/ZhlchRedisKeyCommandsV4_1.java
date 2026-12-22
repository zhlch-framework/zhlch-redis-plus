package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.api.async.RedisKeyAsyncCommands;
import lombok.NonNull;
import org.springframework.data.redis.connection.ExpirationOptions;
import org.springframework.data.redis.connection.convert.Converters;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.util.ObjectUtils;

import java.util.concurrent.TimeUnit;

import static org.springframework.data.redis.core.V4_x.types.ExpirationUtil.isPrecise;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain a number of commands
 * that have not implemented by spring-data-redis 4.2.0.</pre>
 * <pre> 返回中含有 spring-data-redis 4.2.0 中未实现的方法：</pre>
 * <ol>
 *      <li>expiretime/pexpiretime</li>
 * </ol><pre>
 * </pre>
 * Fix bug: <ol>
 *      <li>In applyExpiration(), when expiration.isPrecise() is true, time unit is ms.
 *      You should call pExpire()/pExpireAt(), instead of expire()/expireAt().</li>
 * </ol>
 * 修正 bug: <ol>
 *      <li>applyExpiration() 中的 expiration.isPrecise() 为 true 时，时间单位为 ms
 *      应该调 pExpire()/pExpireAt() 而不是 expire()/expireAt()</li>
 * </ol>
 * @author zhlch
 * @date 2026/11/17
 */
public interface ZhlchRedisKeyCommandsV4_1 extends ZhlchRedisKeyCommands
{
    /**
     * <pre> Get expired time. Unit: second. (The Redis command is expiretime)</pre>
     * <pre> 获取过期时间，单位：秒 (执行的 Redis 命令为 expiretime)</pre>
     */
    default Long expireTime(@NonNull byte[] key)
    {
        return getLettuceConnection().invoke().just(RedisKeyAsyncCommands::expiretime, key);
    }

    /**
     * <pre> Get expired time. (It will convert the time unit to ms first,
     * and then, executes the Redis command, pexpiretime.)</pre>
     * <pre> 获取过期时间 (会先将时间单位转换为毫秒，再执行 Redis 命令 pexpiretime)</pre>
     */
    default Long pexpireTime(@NonNull byte[] key, @NonNull TimeUnit timeUnit)
    {
        return getLettuceConnection().invoke().from(RedisKeyAsyncCommands::pexpiretime, key)
                .get(Converters.millisecondsToTimeUnit(timeUnit));
    }

    /**
     * from spring-data-redis 4.0
     * @see ZhlchRedisKeyCommandsV4_1
     */
    default Boolean applyExpiration(@NonNull byte[] key,
                                    @NonNull Expiration expiration, @NonNull ExpirationOptions options)
    {
        if (expiration.isPersistent()) {
            return persist(key);
        }

        if (ObjectUtils.nullSafeEquals(ExpirationOptions.none(), options)) {
            if (isPrecise(expiration)) {
                if (expiration.isUnixTimestamp()) {
                    return pExpireAt(key, expiration.getExpirationTimeInMilliseconds());
                }
                return pExpire(key, expiration.getExpirationTimeInMilliseconds());
            }
            if (expiration.isUnixTimestamp()) {
                return expireAt(key, expiration.getExpirationTimeInSeconds());
            }
            return expire(key, expiration.getExpirationTimeInSeconds());
        }

        if (isPrecise(expiration)) {
            if (expiration.isUnixTimestamp()) {
                return pExpireAt(key, expiration.getExpirationTimeInMilliseconds(), options.getCondition());
            }
            return pExpire(key, expiration.getExpirationTimeInMilliseconds(), options.getCondition());
        }
        if (expiration.isUnixTimestamp()) {
            return expireAt(key, expiration.getExpirationTimeInSeconds(), options.getCondition());
        }
        return expire(key, expiration.getExpirationTimeInSeconds(), options.getCondition());
    }
}
