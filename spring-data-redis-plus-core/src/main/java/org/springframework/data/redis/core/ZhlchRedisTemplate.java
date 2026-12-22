package org.springframework.data.redis.core;

import org.springframework.data.redis.connection.lettuce.ZhlchRedisConfig;
import com.zhlch.util.ObjUtil;
import io.lettuce.core.ReadFrom;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisKeyCommands;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.V3_4.ZhlchRedisOperationsV3_4;
import org.springframework.data.redis.core.V4_0.ZhlchRedisOperationsV4_0;
import org.springframework.data.redis.core.V4_1.ZhlchRedisOperationsV4_1;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * <pre> The reason of putting this class in this directory is that
 * the field, ZhlchDefaultValueOperations, must be put in this directory, so put it in the same directory.</pre>
 * <pre> 本类放在本文件夹下的原因：成员变量 ZhlchDefaultValueOperations 只能放在这个文件夹下，便统一放在此文件夹下</pre>
 * @author zhlch
 * @date 2026/12/6
 * see subclasses
 */
@Slf4j
public abstract class ZhlchRedisTemplate<K, V> extends RedisTemplate<K, V> implements ZhlchRedisOperations<K, V>,
        ZhlchRedisOperationsV4_1<K, V>, ZhlchRedisOperationsV4_0<K, V>, ZhlchRedisOperationsV3_4<K, V>
{
    private boolean isUpstream = true;

    private boolean isOnlyReplica;

    private final Boolean isWarningWhenNotUpstream;

    @SuppressWarnings("rawtypes")
    private final RedisSerializer keySerializer;
    @SuppressWarnings("rawtypes")
    private final RedisSerializer valueSerializer;

    private final ZhlchDefaultValueOperations<K, V> zhlchValueOps;

    public ZhlchRedisTemplate(ZhlchRedisConfig.ZhlchRedisTemplateArgs args)
    {
        super.setKeySerializer(keySerializer = ObjUtil.requireNotNull(args.keySerializer()));
        super.setValueSerializer(valueSerializer = ObjUtil.requireNotNull(args.valueSerializer()));
        isWarningWhenNotUpstream = args.isWarningWhenNotUpstream();
        zhlchValueOps = new ZhlchDefaultValueOperations<>(this, args);
    }

    @Override
    public List<Object> executePipelined(@NonNull SessionCallback<?> session, RedisSerializer<?> resultSerializer)
    {
        warningWhenNotUpstream();
        return super.executePipelined(session, resultSerializer);
    }

    private void warningWhenNotUpstream()
    {
        if (isWarningWhenNotUpstream != null && !isWarningWhenNotUpstream) {
            return;
        }
        // If not (only read master or preferentially read master), it will reach the following code.
        if (!isUpstream) {  // 不(只读主库/优先读主库)，走这里
            String errorMsg = "Tips: In application.yml, if spring.data.redis.lettuce.read-from is not upstream, " +
                    "when not read from master, cannot read the key that is set in pipeline just now. " +
                    "(It depends on the mechanism of Redis, that in pipeline, the execution of the next command " +
                    "does NOT wait util save the data of the previous write commands to replicas.)" +
                    "\nIf you understand what I said, you can use \"@Bean public Boolean zhlchWarningWhenNotUpstream() " +
                    "{ return false; }\" to disable warning.\n\n" +
                    "Tips: application.yml 中 spring.data.redis.lettuce.read-from 不为 upstream (主库) 时，" +
                    "读的不是主库就无法读到 pipeline 中刚写的键 (这由 Redis 机制决定，pipeline 中写操作不等从库落库，就继续执行)" +
                    "\n已知晓可通过 @Bean public Boolean zhlchWarningWhenNotUpstream() { return false; } 关闭警告";

            if (isOnlyReplica) {  // If only read replica
                // 只读从库，输出 error 级别的警告 (pipeline 中必然读不到刚写的键)
                log.error(errorMsg);
            } else {  // If may read replica
                // 可能读从库，输出 warn 级别的警告 (pipeline 中可能读不到刚写的键，要看读的是主库还是从库)
                log.warn(errorMsg);
            }
        }
    }

    @Override
    public List<Object> executePipelined(@NonNull RedisCallback<?> action, RedisSerializer<?> resultSerializer)
    {
        warningWhenNotUpstream();
        return super.executePipelined(action, resultSerializer);
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the parent class,
     * that method, doWithKeys(), is private, and cannot be called by the indirect subclasses outside this directory.</pre>
     * <pre> 添加原因：父类的 doWithKeys() 方法是 private 的，间接子类无法直接调用</pre>
     */
    protected <T> T doWithKey(@NonNull Function<RedisKeyCommands, T> action)
    {
        return execute((RedisCallback<? extends T>) connection ->
                action.apply(connection.keyCommands()), true);
    }

    @Override
    public ZhlchValueOperations<K, V> opsForValue()
    {
        return zhlchValueOps;
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the parent class,
     * that method is private, and cannot be called by the indirect subclasses.</pre>
     * <pre> 添加原因：父类的方法是 private 的，间接子类无法直接调用</pre>
     */
    @SuppressWarnings("unchecked")
    protected byte[] rawKey(@NonNull K key)
    {
        return keySerializer == null ? (byte[]) key : keySerializer.serialize(key);
    }

    /**
     * <pre> The reason of adding this method is although there is an equivalent method in the parent class,
     * that method is private, and cannot be called by the indirect subclasses.</pre>
     * <pre> 添加原因：父类的方法是 private 的，间接子类无法直接调用</pre>
     */
    @SuppressWarnings("unchecked")
    protected byte[] rawValue(V value)
    {
        return valueSerializer == null ? (byte[]) value : valueSerializer.serialize(value);
    }

    @Override
    public void setConnectionFactory(@NonNull RedisConnectionFactory redisConnectionFactory)
    {
        super.setConnectionFactory(redisConnectionFactory);
        Optional<ReadFrom> readFromOptional = ((LettuceConnectionFactory) redisConnectionFactory)
                .getClientConfiguration().getReadFrom();

        readFromOptional.ifPresent(readFrom -> {
            isUpstream = readFrom == ReadFrom.UPSTREAM_PREFERRED || readFrom == ReadFrom.UPSTREAM
                    || readFrom == ReadFrom.MASTER_PREFERRED || readFrom == ReadFrom.MASTER;
            isOnlyReplica = readFrom == ReadFrom.ANY_REPLICA || readFrom == ReadFrom.REPLICA;
        });
    }
}
