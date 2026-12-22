package org.springframework.data.redis.connection.lettuce;

import com.zhlch.log.exception.AfterExceptionLogException;
import com.zhlch.log.exception.sys.ReflectException;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import jakarta.annotation.Nullable;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.core.ZhlchRedisTemplate;

import java.lang.reflect.Field;
import java.time.Duration;

import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;

/**
 * <pre> The reason of putting this class in this directory is that
 * the related files, ZhlchLettuce...Commands, must be put in this directory, so put it in the same directory.
 * The purpose is using the custom ZhlchLettuceConnection instead of LettuceConnection.</pre>
 * <pre> 本类放在本文件夹下的原因：相关文件 ZhlchLettuce...Commands 只能放在这个文件夹下，便统一放在此文件夹下
 * for new LettuceConnection 的自定义子类 ZhlchLettuceConnection</pre>
 * @author zhlch
 * @date 2026/11/23
 * @see ZhlchRedisTemplate
 */
public class ZhlchLettuceConnectionFactory extends LettuceConnectionFactory
{
    public ZhlchLettuceConnectionFactory(RedisConfiguration redisConfiguration,
                                         LettuceClientConfiguration clientConfiguration)
    {
        super(redisConfiguration, clientConfiguration);
    }

    public ZhlchLettuceConnectionFactory(RedisClusterConfiguration clusterConfiguration,
                                         LettuceClientConfiguration clientConfiguration)
    {
        super(clusterConfiguration, clientConfiguration);
    }

    public ZhlchLettuceConnectionFactory(RedisSentinelConfiguration sentinelConfiguration,
                                         LettuceClientConfiguration clientConfiguration)
    {
        super(sentinelConfiguration, clientConfiguration);
    }

    public ZhlchLettuceConnectionFactory(RedisStandaloneConfiguration standaloneConfiguration,
                                         LettuceClientConfiguration clientConfiguration)
    {
        super(standaloneConfiguration, clientConfiguration);
    }

    @Override
    protected LettuceConnection doCreateLettuceConnection(
            @Nullable StatefulRedisConnection<byte[], byte[]> sharedConnection, LettuceConnectionProvider connectionProvider,
            long timeout, int database)
    {
        LettuceConnection connection = new ZhlchLettuceConnection(sharedConnection, connectionProvider, timeout, database);

        return setPipeliningFlushPolicy(connection);
    }

    private LettuceConnection setPipeliningFlushPolicy(LettuceConnection connection)
    {
        try {
            Field policyField = LettuceConnectionFactory.class.getDeclaredField("pipeliningFlushPolicy");
            policyField.setAccessible(true);

            connection.setPipeliningFlushPolicy((LettuceConnection.PipeliningFlushPolicy) policyField.get(this));

            return connection;
        } catch (IllegalAccessException | NoSuchFieldException ex) {
            Exception e = new ReflectException(ex);
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    @Override
    protected LettuceClusterConnection doCreateLettuceClusterConnection(
            @Nullable StatefulRedisClusterConnection<byte[], byte[]> sharedConnection,
            LettuceConnectionProvider connectionProvider, ClusterTopologyProvider topologyProvider,
            ClusterCommandExecutor clusterCommandExecutor, Duration commandTimeout)
    {
        LettuceClusterConnection connection = new ZhlchLettuceClusterConnection(sharedConnection, connectionProvider,
                topologyProvider, clusterCommandExecutor, commandTimeout);

        return (LettuceClusterConnection) setPipeliningFlushPolicy(connection);
    }
}
