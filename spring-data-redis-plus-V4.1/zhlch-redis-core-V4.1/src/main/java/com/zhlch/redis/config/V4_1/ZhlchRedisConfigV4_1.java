package com.zhlch.redis.config.V4_1;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.V4_1.ZhlchRedisTemplateV4_1;

/**
 * @author zhlch
 * @date 2026/12/5
 */
@Configuration
public class ZhlchRedisConfigV4_1
{
    @Bean
    @Order(4_001_002)  // 4.1.2 means 4.1.x - 4.2.0
    public ZhlchRedisConfig.ZhlchRedisTemplateBuilder<?, ?> zhlchRedisTemplateV4_1()
    {
        return ZhlchRedisTemplateV4_1::new;
    }
}
