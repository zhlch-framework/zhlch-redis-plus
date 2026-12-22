package org.springframework.data.redis.core.V3_4;

import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;
import org.springframework.data.redis.core.V3_4.expire.ExpireChanges;
import org.springframework.data.redis.core.types.Expiration;

/**
 * @author zhlch
 * @date 2026/12/8
 * see ZhlchRedisTemplateV3_4
 * see ZhlchRedisKeyCommandsV3_4
 */
public interface ZhlchRedisOperationsV3_4<K, V> extends RedisOperations<K, V>
{
    /**
     * expire/expireAt/pexpire/pexpireAt [key] [seconds/unix-time-sec] (nx/xx/gt/lt)
     * @param options You can choose one of nx/xx/gt/lt. 可选，可设置 nx/xx/gt/lt 中的一个
     */
    default @Nullable ExpireChanges.ExpiryChangeState expire(@NonNull K key, @NonNull Expiration expiration,
                                                             @NonNull ExpirationOptions options)
    {
        org.springframework.data.redis.connection.ExpirationOptions opt;

        switch (options.getCondition()) {
            case NX -> opt = SpringExpirationOptEnum.NX.opt;
            case XX -> opt = SpringExpirationOptEnum.XX.opt;
            case GT -> opt = SpringExpirationOptEnum.GT.opt;
            case LT -> opt = SpringExpirationOptEnum.LT.opt;
            default -> opt = SpringExpirationOptEnum.ALWAYS.opt;
        }
        org.springframework.data.redis.core.ExpireChanges.ExpiryChangeState
                expireChangeState = expire(key, expiration, opt);

        return ExpireChanges.ExpiryChangeState.of(expireChangeState.value());
    }

    /**
     * <pre> The optional arguments enum of Redis command EXPIRE
     * The purpose of this class is to let ExpirationOptions become singleton.</pre>
     * <pre> Redis 的 EXPIRE 命令选项枚举
     * 本类目的：让 ExpirationOptions 成为单例对象</pre>
     */
    enum SpringExpirationOptEnum
    {
        // The default value of not using options. 不使用命令选项时的默认值
        ALWAYS(org.springframework.data.redis.connection.ExpirationOptions.builder().build()),
        NX(org.springframework.data.redis.connection.ExpirationOptions.builder().nx().build()),
        XX(org.springframework.data.redis.connection.ExpirationOptions.builder().xx().build()),
        // Comment from .gt(): Apply to fields when the new expiration is greater than the current one.
        GT(org.springframework.data.redis.connection.ExpirationOptions.builder().gt().build()),
        // Comment from .lt(): Apply to fields when the new expiration is lower than the current one.
        LT(org.springframework.data.redis.connection.ExpirationOptions.builder().lt().build());

        public final org.springframework.data.redis.connection.ExpirationOptions opt;

        SpringExpirationOptEnum(org.springframework.data.redis.connection.ExpirationOptions opt)
        {
            this.opt = opt;
        }
    }

    /**
     * <pre> The return operations contain 0 commands
     * that have not implemented by spring-data-redis 3.4.x.</pre>
     * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
     * <ol>
     *      <li></li>
     * </ol>
     * @return ZhlchValueOperationsV3_4 is the indirect subinterface of ValueOperations.
     */
    ZhlchValueOperationsV3_4<K, V> opsForValue();
}
