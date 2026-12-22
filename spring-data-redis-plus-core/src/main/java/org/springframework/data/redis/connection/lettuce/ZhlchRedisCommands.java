package org.springframework.data.redis.connection.lettuce;

import org.springframework.data.redis.core.ZhlchRedisTemplate;

/**
 * <pre> The reason of putting this class in this directory is that
 * the subinterfaces, ZhlchRedis...Commands, must be put in this directory, so put it in the same directory.</pre>
 * <pre> 本类放在本文件夹下的原因：子接口 ZhlchRedis...Commands 只能放在这个文件夹下，便统一放在此文件夹下</pre>
 * @author zhlch
 * @date 2026/11/17
 * @see ZhlchRedisTemplate
 */
public interface ZhlchRedisCommands
{
    LettuceConnection getLettuceConnection();
}
