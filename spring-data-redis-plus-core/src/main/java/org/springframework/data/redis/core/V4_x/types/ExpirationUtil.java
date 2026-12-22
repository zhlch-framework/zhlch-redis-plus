package org.springframework.data.redis.core.V4_x.types;

import org.springframework.data.redis.core.types.Expiration;

import java.util.concurrent.TimeUnit;

/**
 * @date 2026/12/4
 */
public class ExpirationUtil
{
    /**
     * from spring-boot-redis 4.0 Expiration
     * @since 4.0
     */
    public static boolean isPrecise(Expiration expiration)
    {
        return expiration.getTimeUnit() == TimeUnit.MILLISECONDS;
    }
}
