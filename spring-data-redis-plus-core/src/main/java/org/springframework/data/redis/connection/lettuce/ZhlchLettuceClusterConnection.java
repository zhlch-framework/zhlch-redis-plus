package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import jakarta.annotation.Nullable;
import org.springframework.data.redis.connection.ClusterCommandExecutor;
import org.springframework.data.redis.connection.ClusterTopologyProvider;
import org.springframework.data.redis.connection.RedisKeyCommands;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.ZhlchRedisTemplate;

import java.time.Duration;

/**
 * <pre> The reason of putting this class in this directory is that
 * the related files, ZhlchLettuceCluster...Commands, must be put in this directory, so put it in the same directory.
 * The purpose is to override keyCommands() and stringCommands().</pre>
 * <pre> 本类放在本文件夹下的原因：相关文件 ZhlchLettuceCluster...Commands 只能放在这个文件夹下，便统一放在此文件夹下
 * for 重写 keyCommands() 和 stringCommands()</pre>
 * @author zhlch
 * @date 2026/11/23
 * @see ZhlchRedisTemplate
 */
public class ZhlchLettuceClusterConnection extends LettuceClusterConnection
{
    private final LettuceClusterKeyCommands zhlchKeyCommands = new ZhlchLettuceClusterKeyCommands(this);

    private final LettuceClusterStringCommands zhlchStringCommands = new ZhlchLettuceClusterStringCommands(this);

    public ZhlchLettuceClusterConnection(RedisClusterClient clusterClient)
    {
        super(clusterClient);
    }

    public ZhlchLettuceClusterConnection(RedisClusterClient clusterClient, ClusterCommandExecutor executor)
    {
        super(clusterClient, executor);
    }

    public ZhlchLettuceClusterConnection(RedisClusterClient clusterClient, ClusterCommandExecutor executor, Duration timeout)
    {
        super(clusterClient, executor, timeout);
    }

    public ZhlchLettuceClusterConnection(LettuceConnectionProvider connectionProvider)
    {
        super(connectionProvider);
    }

    public ZhlchLettuceClusterConnection(LettuceConnectionProvider connectionProvider, ClusterCommandExecutor executor)
    {
        super(connectionProvider, executor);
    }

    public ZhlchLettuceClusterConnection(LettuceConnectionProvider connectionProvider, ClusterCommandExecutor executor,
                                    Duration timeout)
    {
        super(connectionProvider, executor, timeout);
    }

    protected ZhlchLettuceClusterConnection(@Nullable StatefulRedisClusterConnection<byte[], byte[]> sharedConnection,
                                            LettuceConnectionProvider connectionProvider, ClusterTopologyProvider clusterTopologyProvider,
                                            ClusterCommandExecutor executor, Duration timeout)
    {
        super(sharedConnection, connectionProvider, clusterTopologyProvider, executor, timeout);
    }

    @Override
    public RedisKeyCommands keyCommands()
    {
        return zhlchKeyCommands;
    }

    @Override
    public RedisStringCommands stringCommands()
    {
        return zhlchStringCommands;
    }
}
