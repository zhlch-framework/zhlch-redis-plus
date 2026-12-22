package com.zhlch;

import com.zhlch.cash.config.ZhlchCashConfig;
import com.zhlch.test.ZhlchCashTestController;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author zhlch
 * @date 2026/10/30
 */
@SpringBootApplication
// // springboot4.0+ Exclude useless AutoConfig. 排除自动配置类消除该日志及无用的初始化开销
// @SpringBootApplication(exclude = DataRedisRepositoriesAutoConfiguration.class)
@ComponentScan(
        // basePackages = {<Replace with your package(s) of Application class file like "com.zhlch">},
        basePackageClasses = {ZhlchCashConfig.class, ZhlchCashTestController.class}
)
public class RedisTestApplication
{
    public static void main(String[] args)
    {
        // TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(RedisTestApplication.class, args);
    }
}
