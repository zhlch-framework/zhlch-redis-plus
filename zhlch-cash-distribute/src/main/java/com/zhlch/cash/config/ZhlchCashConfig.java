package com.zhlch.cash.config;

import com.zhlch.cash.service.RedisService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;

/**
 * @author zhlch
 * @date 2026/11/16
 */
@Configuration
@ComponentScan(value = "com.zhlch.redis.config", basePackageClasses = ZhlchRedisConfig.class)
public class ZhlchCashConfig
{
    @Bean
    public RedisService zhlchRedisService()
    {
        return new RedisService();
    }

    // @Bean
    // public RedisSerializer<?> zhlchRedisValueSerializer(@Qualifier("Replace with yours") ObjectMapper objectMapper)
    // {
    //     return new DefaultTypingRedisSerializer<>(objectMapper);
    // }
    //
    // @Bean
    // public Boolean zhlchWarningWhenNotUpstream()
    // {
    //     return false;  // If understood, you can disable warning. 已知晓，可关闭警告
    // }
    //
    // @Bean
    // public Integer zhlchDoubleDecimalPlaces()
    // {
    //     return 6;  // 保留6位小数，剩余9-10位(32bits)的正数部分可以刚好放下无符号 int
    // }
    //
    // @Bean
    // public ReadFrom zhlchReadFrom()
    // {
    //     return ReadFrom.ANY_REPLICA;
    // }
    //
    // // /**
    // //  * since 4.0
    // //  */
    // // @Bean
    // // public LettuceClientConfigurationBuilderCustomizer lettuceClientConfigurationBuilderCustomizer()
    // // {
    // //     return clientConfigurationBuilder ->
    // //             clientConfigurationBuilder.readFrom(ReadFrom.ANY_REPLICA);
    // // }
}
