package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.ExpireArgs;
import io.lettuce.core.api.async.RedisKeyAsyncCommands;
import io.lettuce.core.protocol.CommandArgs;
import lombok.NonNull;
import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.util.ObjectUtils;

import static org.springframework.data.redis.core.V4_x.types.ExpirationUtil.isPrecise;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain 1 command
 * that have not implemented by spring-data-redis 3.4.x.</pre>
 * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
 * <ol>
 *      <li>(p)expire(at) with argument, gt/lt</li>
 * </ol>
 * from spring-boot-redis 3.5
 * @date 2026/12/3
 */
public interface ZhlchRedisKeyCommandsV3_4 extends ZhlchRedisKeyCommandsV4_0
{
    /**
     * from spring-data-redis 3.5
     * @see ZhlchRedisKeyCommandsV4_1
     */
    default Boolean applyExpirationV3_4(@NonNull byte[] key,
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

    /**
     * from spring-data-redis 3.5
     */
    default Boolean expire(@NonNull byte[] key, long seconds, @NonNull ExpirationOptions.Condition condition)
    {
        return getLettuceConnection().invoke().just(RedisKeyAsyncCommands::expire, key, seconds, getExpireArgs(condition));
    }

    /**
     * from spring-data-redis 3.5
     */
    default Boolean pExpire(@NonNull byte[] key, long millis, @NonNull ExpirationOptions.Condition condition)
    {
        return getLettuceConnection().invoke().just(RedisKeyAsyncCommands::pexpire, key, millis, getExpireArgs(condition));
    }

    /**
     * from spring-data-redis 3.5
     */
    default Boolean expireAt(@NonNull byte[] key, long unixTime, @NonNull ExpirationOptions.Condition condition)
    {
        return getLettuceConnection().invoke().just(RedisKeyAsyncCommands::expireat,
                key, unixTime, getExpireArgs(condition));
    }

    /**
     * from spring-data-redis 3.5
     */
    default Boolean pExpireAt(@NonNull byte[] key, long unixTimeInMillis, @NonNull ExpirationOptions.Condition condition)
    {
        return getLettuceConnection().invoke().just(RedisKeyAsyncCommands::pexpireat,
                key, unixTimeInMillis, getExpireArgs(condition));
    }

    /**
     * from spring-data-redis 3.5
     */
    default ExpireArgs getExpireArgs(@NonNull ExpirationOptions.Condition condition)
    {
        return new ExpireArgs()
        {
            @Override
            public <K, V> void build(CommandArgs<K, V> args)
            {
                if (ObjectUtils.nullSafeEquals(condition, ExpirationOptions.Condition.ALWAYS)) {
                    return;
                }
                args.add(condition.name());
            }
        };
    }
}
