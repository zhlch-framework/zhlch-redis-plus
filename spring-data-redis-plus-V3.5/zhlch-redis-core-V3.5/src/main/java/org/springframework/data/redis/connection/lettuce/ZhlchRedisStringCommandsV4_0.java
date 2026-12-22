package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.SetArgs;
import io.lettuce.core.api.async.RedisStringAsyncCommands;
import lombok.NonNull;
import org.springframework.data.redis.core.V4_0.CompareCondition;
import org.springframework.data.redis.core.V4_0.set_if.SetCondition;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.util.Assert;

import java.util.function.Function;
import java.util.function.LongFunction;

import static org.springframework.data.redis.connection.lettuce.ZhlchRedisKeyCommandsV4_0.toCompareCondition;
import static org.springframework.data.redis.core.V4_x.types.ExpirationUtil.isPrecise;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain 2 commands
 * that have not implemented by spring-data-redis 4.0.x.</pre>
 * <pre> 返回中含有 spring-data-redis 4.0.x 中未实现的方法：</pre>
 * <ol>
 *      <li>set ifeq/ifne keepttl</li>
 *      <li>set get</li>
 *      <li>set, getex with argument, exat/pxat. (Original only has argument, ex/px.)
 *      set, getex 设置过期时间 (原来只能设置过期时间间隔)</li>
 * </ol>
 * from spring-boot-redis 4.1
 * @date 2026/12/3
 */
public interface ZhlchRedisStringCommandsV4_0 extends ZhlchRedisStringCommandsV4_1
{
    /**
     * set (nx/xx/ifeq/ifne) (ex/exat/px/pxat/keepttl)
     */
    default Boolean set(@NonNull byte[] key, @NonNull byte[] value,
                        @NonNull SetCondition condition, @NonNull Expiration expiration)
    {
        SetArgs args = toSetArgs(expiration, condition);

        return getLettuceConnection().invoke().from(RedisStringAsyncCommands::set, key, value, args)
                .orElse(LettuceConverters::stringToBoolean, false);
    }

    /**
     * set (nx/xx/ifeq/ifne) get (ex/exat/px/pxat/keepttl)
     */
    default byte[] setGet(@NonNull byte[] key, @NonNull byte[] value,
                          @NonNull SetCondition condition, @NonNull Expiration expiration)
    {
        SetArgs args = toSetArgs(expiration, condition);

        return getLettuceConnection().invoke().just(RedisStringAsyncCommands::setGet, key, value, args);
    }

    /**
     * from spring-boot-redis 4.1 LettuceConverters
     */
    default SetArgs toSetArgs(Expiration expiration, SetCondition condition)
    {
        return toSetArgs(expiration, condition, Function.identity());
    }

    /**
     * from spring-boot-redis 4.1 LettuceConverters
     */
    default <T> SetArgs toSetArgs(Expiration expiration, SetCondition condition, Function<byte[], T> valueConverter)
    {
        SetArgs args = applySetExpiration(new SetArgs(), expiration);

        switch (condition.keyCondition()) {
            case IF_ABSENT -> args.nx();
            case IF_PRESENT -> args.xx();
            case UPSERT -> {}
        }
        CompareCondition compareCondition = condition.compareCondition();

        if (compareCondition != null) {
            args.compareCondition(toCompareCondition(compareCondition, valueConverter));
        }
        return args;
    }

    /**
     * from spring-boot-redis 4.1 LettuceConverters
     */
    default SetArgs applySetExpiration(SetArgs args, Expiration expiration)
    {
        if (expiration.isKeepTtl()) {
            return args.keepttl();
        }
        if (expiration.isPersistent()) {
            return args;
        }
        ExpirationAdapter adapter = ExpirationAdapter.of(expiration);

        if (isPrecise(expiration)) {
            return adapter.apply(args::px, args::pxAt);
        }
        return adapter.apply(args::ex, args::exAt);
    }

    /**
     * Adapter to apply {@link Expiration}. (from spring-boot-redis 4.0 LettuceConverters)
     */
    record ExpirationAdapter(Expiration expiration)
    {
        public ExpirationAdapter {
            Assert.isTrue(!expiration.isPersistent(), "Expiration does not define an expiry");
        }

        /**
         * Create a new ExpirationAdapter
         */
        public static ExpirationAdapter of(Expiration expiration)
        {
            return new ExpirationAdapter(expiration);
        }

        /**
         * Apply expiration to
         *
         * @param expire expiration mapping function.
         * @param expireAt expiration-at mapping function.
         */
        public <T> T apply(LongFunction<T> expire, LongFunction<T> expireAt)
        {
            long ttl = isPrecise(expiration) ? expiration.getExpirationTimeInMilliseconds()
                    : expiration.getExpirationTimeInSeconds();

            return expiration.isUnixTimestamp() ? expireAt.apply(ttl) : expire.apply(ttl);
        }
    }
}
