package org.springframework.data.redis.connection.lettuce;

import lombok.NonNull;

/**
 * <pre> The reason of putting this class in this directory is that
 * the parent class, LettuceClusterKeyCommands, is package-private, and cannot be inherited outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：父类 LettuceClusterKeyCommands 是 package-private 的，无法在本文件夹外继承</pre>
 * @author zhlch
 * @date 2026/12/5
 * @see ZhlchRedisKeyCommandsV4_0
 * @see ZhlchRedisKeyCommandsV3_4
 */
class ZhlchLettuceClusterKeyCommands extends LettuceClusterKeyCommands implements ZhlchRedisKeyCommandsV3_4
{
    private final LettuceConnection zhlchConnection;

    ZhlchLettuceClusterKeyCommands(@NonNull LettuceClusterConnection connection)
    {
        super(connection);
        zhlchConnection = connection;
    }

    @Override
    public LettuceConnection getLettuceConnection()
    {
        return zhlchConnection;
    }
}
