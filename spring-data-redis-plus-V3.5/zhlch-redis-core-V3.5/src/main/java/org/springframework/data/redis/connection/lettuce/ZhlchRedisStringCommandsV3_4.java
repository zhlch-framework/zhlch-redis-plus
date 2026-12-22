package org.springframework.data.redis.connection.lettuce;

/**
 * <pre> The reason of putting this class in this directory is that
 * the class, LettuceConnection, is package-private, and cannot call invoke() outside this directory.</pre>
 * <pre> 本类放在本文件夹下的原因：LettuceConnection 是 package-private 的，无法在本文件夹外调用 invoke() 等方法</pre>
 * <pre> The return operations contain 0 commands
 * that have not implemented by spring-data-redis 3.4.x.</pre>
 * <pre> 返回中含有 spring-data-redis 3.4.x 中未实现的方法：</pre>
 * <ol>
 *      <li></li>
 * </ol>
 * from spring-boot-redis 3.5
 * @date 2026/12/8
 */
public interface ZhlchRedisStringCommandsV3_4 extends ZhlchRedisStringCommandsV4_0
{
}
