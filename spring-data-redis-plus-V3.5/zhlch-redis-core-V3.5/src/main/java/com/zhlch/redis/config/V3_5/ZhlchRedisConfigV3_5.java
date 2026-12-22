package com.zhlch.redis.config.V3_5;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.V3_4.ZhlchRedisTemplateV3_4;

/**
 * @author zhlch
 * @date 2026/12/5
 */
@Configuration
public class ZhlchRedisConfigV3_5
{
    @Bean
    @Order(3_000_013)  // 3.0.13 means 3.0.x - 4.0.x
    public ZhlchRedisConfig.ZhlchRedisTemplateBuilder<?, ?> zhlchRedisTemplateV3_4()
    {
        return ZhlchRedisTemplateV3_4::new;
    }
}
