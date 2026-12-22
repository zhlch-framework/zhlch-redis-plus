package org.springframework.data.redis.connection.lettuce;

import org.springframework.data.redis.connection.RedisStringCommands;

/**
 * <pre> The reason of putting this class in this directory is that
 * the subinterfaces, Zhlch...StringCommands(Vx_x), must be put in this directory, so put it in the same directory.</pre>
 * <pre> 本类放在本文件夹下的原因：子接口 Zhlch...StringCommands(Vx_x) 只能放在这个文件夹下，便统一放在此文件夹下</pre>
 * @author zhlch
 * @date 2026/12/6
 */
public interface ZhlchRedisStringCommands extends RedisStringCommands, ZhlchRedisCommands
{
}
