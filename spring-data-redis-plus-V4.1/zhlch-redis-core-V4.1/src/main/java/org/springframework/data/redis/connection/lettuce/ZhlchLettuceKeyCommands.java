package org.springframework.data.redis.connection.lettuce;

import lombok.NonNull;

/**
 * <pre> The reason of putting this class in this directory is that
 * the parent class, LettuceKeyCommands, is package-private, and cannot be inherited outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：父类 LettuceKeyCommands 是 package-private 的，无法在本文件夹外继承</pre>
 * @author zhlch
 * @date 2026/11/17
 * @see ZhlchRedisKeyCommandsV4_1
 */
class ZhlchLettuceKeyCommands extends LettuceKeyCommands implements ZhlchRedisKeyCommandsV4_1
{
    private final LettuceConnection zhlchConnection;

    ZhlchLettuceKeyCommands(@NonNull LettuceConnection connection)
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
