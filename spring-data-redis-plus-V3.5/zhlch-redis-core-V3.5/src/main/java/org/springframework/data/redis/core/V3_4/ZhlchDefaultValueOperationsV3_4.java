package org.springframework.data.redis.core.V3_4;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import lombok.NonNull;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV3_4;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisStringCommandsV4_0;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.V4_0.ZhlchDefaultValueOperationsV4_0;

/**
 * @date 2026/12/8
 * @see ZhlchRedisStringCommandsV4_0
 * @see ZhlchRedisStringCommandsV3_4
 */
public class ZhlchDefaultValueOperationsV3_4<K, V> extends ZhlchDefaultValueOperationsV4_0<K, V>
{
    protected ZhlchDefaultValueOperationsV3_4(@NonNull RedisTemplate<K, V> template,
                                              ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super(template, args);
    }
}
