package org.springframework.data.redis.connection.lettuce;

import lombok.NonNull;

/**
 * <pre> The reason of putting this class in this directory is that
 * the parent class, LettuceClusterStringCommands, is package-private, and cannot be inherited outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：父类 LettuceClusterStringCommands 是 package-private 的，无法在本文件夹外继承</pre>
 * @author zhlch
 * @date 2026/11/21
 * @see ZhlchRedisStringCommands
 */
class ZhlchLettuceClusterStringCommands extends LettuceClusterStringCommands implements ZhlchRedisStringCommands
{
    private final LettuceConnection zhlchConnection;

    ZhlchLettuceClusterStringCommands(@NonNull LettuceClusterConnection connection)
    {
        super(connection);
        this.zhlchConnection = connection;
    }

    @Override
    public LettuceConnection getLettuceConnection()
    {
        return zhlchConnection;
    }
}
