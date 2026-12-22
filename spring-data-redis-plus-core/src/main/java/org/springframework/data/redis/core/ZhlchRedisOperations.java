package org.springframework.data.redis.core;

/**
 * <pre> The reason of putting this class in this directory is that
 * the field, ZhlchDefaultValueOperations, of impl must be put in this directory, so put it in the same directory.</pre>
 * <pre> 本类放在本文件夹下的原因：实现类的成员变量 ZhlchDefaultValueOperations 只能放在这个文件夹下，便统一放在此文件夹下</pre>
 * @author zhlch
 * @date 2026/12/6
 */
public interface ZhlchRedisOperations<K, V> extends RedisOperations<K, V>
{
}
