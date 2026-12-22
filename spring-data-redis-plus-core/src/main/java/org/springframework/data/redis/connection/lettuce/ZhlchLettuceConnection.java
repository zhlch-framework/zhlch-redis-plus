package org.springframework.data.redis.connection.lettuce;

import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulConnection;
import io.lettuce.core.api.StatefulRedisConnection;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.redis.connection.RedisKeyCommands;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.ZhlchRedisTemplate;

/**
 * <pre> The reason of putting this class in this directory is that
 * the related files, ZhlchLettuce...Commands, must be put in this directory, so put it in the same directory.
 * The purpose is to override keyCommands() and stringCommands().</pre>
 * <pre> 本类放在本文件夹下的原因：相关文件 ZhlchLettuce...Commands 只能放在这个文件夹下，便统一放在此文件夹下
 * for 重写 keyCommands() 和 stringCommands()</pre>
 * @author zhlch
 * @date 2026/11/23
 * @see ZhlchRedisTemplate
 */
public class ZhlchLettuceConnection extends LettuceConnection
{
    private final LettuceKeyCommands zhlchKeyCommands = new ZhlchLettuceKeyCommands(this);

    private final LettuceStringCommands zhlchStringCommands = new ZhlchLettuceStringCommands(this);

    public ZhlchLettuceConnection(long timeout, @NonNull RedisClient client)
    {
        super(timeout, client);
    }

    public ZhlchLettuceConnection(@Nullable StatefulRedisConnection<byte[], byte[]> sharedConnection, long timeout,
                                  @NonNull RedisClient client)
    {
        super(sharedConnection, timeout, client);
    }

    public ZhlchLettuceConnection(@Nullable StatefulRedisConnection<byte[], byte[]> sharedConnection, long timeout,
                                  @NonNull AbstractRedisClient client, int defaultDbIndex)
    {
        super(sharedConnection, timeout, client, defaultDbIndex);
    }

    public ZhlchLettuceConnection(@Nullable StatefulRedisConnection<byte[], byte[]> sharedConnection,
                                  @NonNull LettuceConnectionProvider connectionProvider, long timeout, int defaultDbIndex)
    {
        super(sharedConnection, connectionProvider, timeout, defaultDbIndex);
    }

    ZhlchLettuceConnection(@Nullable StatefulConnection<byte[], byte[]> sharedConnection,
                           @NonNull LettuceConnectionProvider connectionProvider, long timeout, int defaultDbIndex)
    {
        super(sharedConnection, connectionProvider, timeout, defaultDbIndex);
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
