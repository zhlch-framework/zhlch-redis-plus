package org.springframework.data.redis.connection.lettuce;

import com.zhlch.log.exception.AfterExceptionLogException;
import com.zhlch.log.exception.sys.ReflectException;
import com.zhlch.log.exception.sys.illegal.IllegalSysArgumentException;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.ReadFrom;
import io.lettuce.core.resource.ClientResources;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringBootVersion;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZhlchRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.List;

import static com.zhlch.util.ListUtil.getFirst;
import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;

/**
 * <pre> The reason of putting this class in this directory is that
 * 3.4 and lower cannot use 1 simple line of code or config file to configure the ReadFrom of Redis.
 * The only way to configure is to update the field, readFrom, of LettuceClientConfiguration.
 * Because the field is final, it is necessary to use the copy like BeanUtils.copyProperties(source, target).
 * The instance, that needed to be newed, is the package-private impl of LettuceClientConfiguration,
 * so this class cannot locate outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：3.4及以下不能简单的用一行代码或配置文件配置 Redis 的 ReadFrom
 * 只能通过修改 LettuceClientConfiguration 的 readFrom 属性，来配置 Redis 的 ReadFrom
 * 因为其为 final 的，不能直接改，所以就需要使用类似 BeanUtils.copyProperties(source, target) 的方式拷贝到新对象
 * 因为要 new 的 LettuceClientConfiguration 实现类对象是 package-private 的，所以本类无法放在本文件外</pre>
 * @author zhlch
 * @date 2026/12/5
 */
@Slf4j
@Configuration
public class ZhlchRedisConfig
{
    @FunctionalInterface
    public interface ZhlchRedisTemplateBuilder<K, V>
    {
        ZhlchRedisTemplate<K, V> build(ZhlchRedisTemplateArgs args);
    }

    public record ZhlchRedisTemplateArgs(RedisSerializer<?> keySerializer, RedisSerializer<?> valueSerializer,
                                         Boolean isWarningWhenNotUpstream, Integer doubleDecimalPlaces)
    {
        public ZhlchRedisTemplateArgs(RedisSerializer<?> keySerializer, RedisSerializer<?> valueSerializer,
                                      Boolean isWarningWhenNotUpstream, Integer doubleDecimalPlaces)
        {
            // RedisSerializer.json is not safe, because it enables UnsafeDefaultTyping and can be only used for dev/test.
            // RedisSerializer.json() 不安全，只能用作开发测试，因为它用到了 enableUnsafeDefaultTyping()
            this.keySerializer = keySerializer == null ? RedisSerializer.string() : keySerializer;
            this.valueSerializer = valueSerializer == null ? RedisSerializer.string() : valueSerializer;
            this.isWarningWhenNotUpstream = isWarningWhenNotUpstream;
            this.doubleDecimalPlaces = doubleDecimalPlaces;
        }
    }

    @Bean
    public ZhlchRedisTemplateArgs zhlchRedisTemplateArgs(
            @Autowired(required = false) @Qualifier("zhlchRedisKeySerializer") RedisSerializer<?> keySerializer,
            @Autowired(required = false) @Qualifier("zhlchRedisValueSerializer") RedisSerializer<?> valueSerializer,
            @Autowired(required = false) @Qualifier("zhlchWarningWhenNotUpstream") Boolean isWarningWhenNotUpstream,
            @Autowired(required = false) @Qualifier("zhlchDoubleDecimalPlaces") Integer doubleDecimalPlaces)
    {
        return new ZhlchRedisTemplateArgs(keySerializer,
                valueSerializer, isWarningWhenNotUpstream, doubleDecimalPlaces);
    }

    /**
     * @return ZhlchRedisTemplate is the subclass of RedisTemplate.
     * @see ZhlchRedisTemplate Purpose: To implement the function that spring-data-redis does NOT implement
     */
    @Bean
    public RedisTemplate<?, ?> zhlchRedisTemplate(
            List<ZhlchRedisTemplateBuilder<?, ?>> zhlchRedisTemplateBuilderList, ZhlchRedisTemplateArgs args,
            RedisConnectionFactory redisConnectionFactory, @Autowired(required = false) ReadFrom zhlchReadFrom,
            @Qualifier("zhlchSpringBootVersion") int springBootVersion)
    {
        if (!(redisConnectionFactory instanceof LettuceConnectionFactory)) {
            Exception e = new IllegalSysArgumentException("Unsupported redisConnectionFactory impl! Probably it's Jedis.");
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }

        ZhlchRedisTemplate<?, ?> zhlchRedisTemplate = getFirst(zhlchRedisTemplateBuilderList).build(args);
        zhlchRedisTemplate.setConnectionFactory(lettuceConnectionFactoryToZhlch(
                (LettuceConnectionFactory) redisConnectionFactory, zhlchReadFrom, springBootVersion));

        zhlchRedisTemplate.setKeySerializer(args.keySerializer);
        zhlchRedisTemplate.setValueSerializer(args.valueSerializer);

        zhlchRedisTemplate.setHashKeySerializer(args.keySerializer);
        zhlchRedisTemplate.setHashValueSerializer(args.valueSerializer);

        zhlchRedisTemplate.afterPropertiesSet();
        return zhlchRedisTemplate;
    }

    /**
     * Copy the field from lettuceConnectionFactory to the custom subclass authored by Zhlch.
     * @return ZhlchLettuceConnectionFactory is the subclass of LettuceConnectionFactory.
     * @see ZhlchRedisTemplate Purpose: To implement the function that spring-data-redis does NOT implement
     */
    private ZhlchLettuceConnectionFactory lettuceConnectionFactoryToZhlch(
            LettuceConnectionFactory lettuceConnectionFactory, ReadFrom readFrom, int springBootVersion)
    {
        try {
            LettuceClientConfiguration config = lettuceConnectionFactory.getClientConfiguration();
            if (readFrom != null) {
                if (config.getReadFrom().isEmpty())
                {
                    boolean isPooling = config instanceof DefaultLettucePoolingClientConfiguration;
                    LettuceClientConfiguration checkLettuceClientConfig = config;
                    Class<?> poolConfigCls = null;
                    Class<DefaultLettucePoolingClientConfiguration> poolCls = DefaultLettucePoolingClientConfiguration.class;
                    Object poolConfig = null;

                    if (isPooling) {
                        Field clientConfigurationField = poolCls.getDeclaredField("clientConfiguration");
                        clientConfigurationField.setAccessible(true);
                        checkLettuceClientConfig = (LettuceClientConfiguration)
                                clientConfigurationField.get(checkLettuceClientConfig);

                        poolConfigCls = Class.forName("org.apache.commons.pool2.impl.GenericObjectPoolConfig");
                        Field poolConfigField = poolCls.getDeclaredField("poolConfig");
                        poolConfigField.setAccessible(true);
                        poolConfig = poolConfigField.get(config);
                    }

                    if (checkLettuceClientConfig instanceof DefaultLettuceClientConfiguration)
                    {
                        Class<DefaultLettuceClientConfiguration> configCls = DefaultLettuceClientConfiguration.class;
                        Object verify;  // 3.4+ SslVerifyMode verifyMode / 3.3 and lower: boolean verifyPeer
                        Class<?> verifyCls;
                        if (springBootVersion / 1000_000 > 3 ||  // 4.0+
                                (springBootVersion / 1000_000 == 3 && springBootVersion / 1000 % 1000 >= 4))  // 3.4-3.5
                        {
                            verify = configCls.getMethod("getVerifyMode").invoke(config);
                            verifyCls = Class.forName("io.lettuce.core.SslVerifyMode");
                        } else {
                            verify = configCls.getMethod("isVerifyPeer").invoke(config);
                            verifyCls = boolean.class;
                        }
                        config = configCls.getDeclaredConstructor(boolean.class, verifyCls, boolean.class,
                                        ClientResources.class, ClientOptions.class, String.class, ReadFrom.class,
                                        RedisCredentialsProviderFactory.class,
                                        Duration.class, Duration.class, Duration.class)
                                .newInstance(config.isUseSsl(), verify, config.isStartTls(),
                                        config.getClientResources().orElse(null),
                                        config.getClientOptions().orElse(null),
                                        config.getClientName().orElse(null),
                                        readFrom, config.getRedisCredentialsProviderFactory().orElse(null),
                                        config.getCommandTimeout(), config.getShutdownTimeout(),
                                        config.getShutdownQuietPeriod()
                                );
                        if (isPooling) {
                            config = poolCls.getDeclaredConstructor(LettuceClientConfiguration.class, poolConfigCls)
                                    .newInstance(config, poolConfig);
                        }
                    } else {
                        log.warn("ReadFrom={} is not set, because you are not using default LettuceClientConfiguration, " +
                                "DefaultLettuceClientConfiguration, but MutableLettuceClientConfiguration " +
                                "which does not have the field, ReadFrom or Optional<ReadFrom>.", readFrom);
                    }
                } else {
                    Exception e = new IllegalSysArgumentException(
                            "Redis readFrom has already been set. Please only set in one place.");
                    exceptionLogAndThrow(e);
                    throw new AfterExceptionLogException(e);
                }
            }
            Field configField = LettuceConnectionFactory.class.getDeclaredField("configuration");
            configField.setAccessible(true);
            RedisConfiguration redisConfig = (RedisConfiguration) configField.get(lettuceConnectionFactory);

            // Jdk8-17 can only use the following code.
            // 不 cast 无法正确调用对应的构造
            // If not use the cast of redisConfig, then it would NOT call the construct with subclass param.
            // There are constructors of both interface and subclasses.
            ZhlchLettuceConnectionFactory zhlchLettuceConnectionFactory;
            if (redisConfig instanceof RedisClusterConfiguration) {
                zhlchLettuceConnectionFactory = new ZhlchLettuceConnectionFactory(
                        (RedisClusterConfiguration) redisConfig, config);
            } else if (redisConfig instanceof RedisSentinelConfiguration) {
                zhlchLettuceConnectionFactory = new ZhlchLettuceConnectionFactory(
                        (RedisSentinelConfiguration) redisConfig, config);
            } else if (redisConfig instanceof RedisStandaloneConfiguration) {
                zhlchLettuceConnectionFactory = new ZhlchLettuceConnectionFactory(
                        (RedisStandaloneConfiguration) redisConfig, config);
            } else {
                zhlchLettuceConnectionFactory = new ZhlchLettuceConnectionFactory(redisConfig, config);
            }

            // // Jdk21+ can use the following code.
            // ZhlchLettuceConnectionFactory zhlchLettuceConnectionFactory = switch (redisConfig)
            // {
            //     case RedisClusterConfiguration redisClusterConfiguration ->
            //             new ZhlchLettuceConnectionFactory(redisClusterConfiguration, config);
            //     case RedisSentinelConfiguration redisSentinelConfiguration ->
            //             new ZhlchLettuceConnectionFactory(redisSentinelConfiguration, config);
            //     case RedisStandaloneConfiguration redisStandaloneConfiguration ->
            //             new ZhlchLettuceConnectionFactory(redisStandaloneConfiguration, config);
            //     case null, default -> new ZhlchLettuceConnectionFactory(redisConfig, config);
            // };

            for (Field field : LettuceConnectionFactory.class.getDeclaredFields())
            {
                if (Modifier.isFinal(field.getModifiers()) || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                // The field, connection, of every instance must be different, because the field, lock, and different
                // connection instance can ensure that there is no more than 1 thread using the same connection at same time.
                // 每个连接工厂对象的 connection 成员变量必须不同，因为这样成员变量 lock 才能保证同一时间内只有一个线程使用同一个 conn
                if (field.getName().equals("connection") || field.getName().equals("reactiveConnection")) {
                    continue;
                }
                field.setAccessible(true);
                field.set(zhlchLettuceConnectionFactory, field.get(lettuceConnectionFactory));
            }

            if (springBootVersion / 1000_000 > 3 ||  // 4.0+
                    (springBootVersion / 1000_000 == 3 && springBootVersion / 1000 % 1000 >= 2))  // 3.2-3.5
            {
                // 3.2+ The purpose of stop() + start() is to update atomic field, state, from CREATED to STARTED
                // and reset the following fields:
                //      client, clusterCommandExecutor, connectionProvider, reactiveConnectionProvider
                LettuceConnectionFactory.class.getMethod("stop").invoke(zhlchLettuceConnectionFactory);
                LettuceConnectionFactory.class.getMethod("start").invoke(zhlchLettuceConnectionFactory);
                // LettuceConnectionFactory.class.getMethod("stop").invoke(lettuceConnectionFactory);  // optional
            } else {
                // 3.1 and lower
                // The purpose of afterPropertiesSet() is to reset the following fields:
                //      client, clusterCommandExecutor, connectionProvider, reactiveConnectionProvider
                zhlchLettuceConnectionFactory.afterPropertiesSet();
            }
            return zhlchLettuceConnectionFactory;
        } catch (ReflectiveOperationException ex)
        {
            Exception e = new ReflectException(ex);
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    @Bean
    public int zhlchSpringBootVersion()
    {
        String springBootVersion = SpringBootVersion.getVersion();
        String[] springBootVersionArr = springBootVersion.split("\\.");

        if (springBootVersionArr.length != 3) {
            Exception e = new IllegalSysArgumentException(String.format(
                    "SpringBootVersion=%s is wrong.", springBootVersion));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
        int springBootVersionInt = 0, i = 1000_000;

        for (String subSpringBootVersion : springBootVersionArr) {
            springBootVersionInt += Integer.parseInt(subSpringBootVersion) * i;
            i /= 1000;
        }
        return springBootVersionInt;
    }
}
