package org.springframework.data.redis.core;

import org.springframework.data.redis.core.V4_1.ZhlchValueOperationsV4_1;

/**
 * <pre> The reason of putting this class in this directory is that
 * the impl, ZhlchDefaultValueOperations, must be put in this directory, so put it in the same directory.</pre>
 * <pre> 本类放在本文件夹下的原因：实现类 ZhlchDefaultValueOperations 只能放在这个文件夹下，便统一放在此文件夹下</pre>
 * @author zhlch
 * @date 2026/12/6
 */
public interface ZhlchValueOperations<K, V> extends ZhlchValueOperationsV4_1<K, V>
{
}
