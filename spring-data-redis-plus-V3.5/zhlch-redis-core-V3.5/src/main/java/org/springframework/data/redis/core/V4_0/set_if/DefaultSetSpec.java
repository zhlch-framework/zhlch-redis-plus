package org.springframework.data.redis.core.V4_0.set_if;

import jakarta.annotation.Nullable;
import lombok.Getter;
import org.springframework.data.redis.core.V4_0.CompareCondition;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.util.Assert;

import java.time.Duration;
import java.util.function.Function;

import static org.springframework.data.redis.core.V4_0.CompareCondition.ComparisonFunction.DIGEST;
import static org.springframework.data.redis.core.V4_0.CompareCondition.ComparisonFunction.VALUE;
import static org.springframework.data.redis.core.V4_0.set_if.SetCondition.KeyCondition.*;

/**
 * Builder for set operations. (from spring-boot-redis 4.1)
 * @date 2026/12/3
 * @since 4.1
 */
public class DefaultSetSpec<K, V> implements SetSpec<K, V>, SetSpec.ComparisonSpec<K, V>
{
    private @Nullable V value;
    private @Nullable SetCondition.KeyCondition keyCondition;
    private @Nullable CompareCondition.ComparisonFunction comparison;
    private boolean equal;
    @Getter
    private Expiration expiration = Expiration.persistent();
    private @Nullable String digest = null;

    @Override
    public SetSpec<K, V> always()
    {
        this.keyCondition = UPSERT;
        this.comparison = null;
        return this;
    }

    @Override
    public SetSpec<K, V> ifAbsent()
    {
        this.keyCondition = IF_ABSENT;
        this.comparison = null;
        return this;
    }

    @Override
    public SetSpec<K, V> ifPresent()
    {
        this.keyCondition = IF_PRESENT;
        this.comparison = null;
        return this;
    }

    @Override
    public ComparisonSpec<K, V> ifEquals()
    {
        this.keyCondition = null;
        this.equal = true;
        return this;
    }

    @Override
    public ComparisonSpec<K, V> ifNotEquals()
    {
        this.keyCondition = null;
        this.equal = false;
        return this;
    }

    @Override
    public SetSpec<K, V> keepTtl()
    {
        this.expiration = Expiration.keepTtl();
        return this;
    }

    @Override
    public SetSpec<K, V> expiration(Expiration expiration)
    {
        this.expiration = expiration;
        return this;
    }

    @Override
    public SetSpec<K, V> expire(Duration timeout)
    {
        this.expiration = Expiration.from(timeout);
        return this;
    }

    @Override
    public SetSpec<K, V> value(V value)
    {
        this.keyCondition = null;
        this.comparison = VALUE;
        this.value = value;
        this.digest = null;
        return this;
    }

    @Override
    public SetSpec<K, V> digest(String hex16)
    {
        this.keyCondition = null;
        this.comparison = DIGEST;
        this.value = null;
        this.digest = hex16;
        return this;
    }

    public SetCondition toSetCondition(Function<V, byte[]> serializer)
    {
        if (comparison != null) {
            return switch (comparison) {
                case VALUE -> {
                    Assert.notNull(value, "Value must not be null");
                    yield equal ? SetCondition.ifEquals(serializer.apply(value))
                            : SetCondition.ifNotEquals(serializer.apply(value));
                }
                case DIGEST -> {
                    Assert.notNull(digest, "Digest must not be null");
                    yield equal ? SetCondition.ifDigestEquals(this.digest) : SetCondition.ifDigestNotEquals(this.digest);
                }
            };
        }
        if (keyCondition != null) {
            return switch (keyCondition) {
                case UPSERT -> SetCondition.upsert();
                case IF_ABSENT -> SetCondition.ifAbsent();
                case IF_PRESENT -> SetCondition.ifPresent();
            };
        }
        return SetCondition.upsert();
    }
}
