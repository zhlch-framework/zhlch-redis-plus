package org.springframework.data.redis.core.V4_0.delex_if;

import jakarta.annotation.Nullable;
import org.springframework.data.redis.core.V4_0.CompareCondition;
import org.springframework.util.Assert;

import java.util.function.Function;

/**
 * Builder for delete operations (from spring-data-redis 4.1)
 * @date 2026/12/3
 * @since 4.1
 */
public class DefaultDeleteSpec<K, V> implements DeleteSpec<K, V>, DeleteSpec.ComparisonSpec<K, V>
{
    private @Nullable V value;

    private @Nullable CompareCondition.ComparisonFunction comparison;

    private boolean equal;

    private @Nullable String digest;

    @Override
    public DeleteSpec<K, V> always()
    {
        this.comparison = null;
        return this;
    }

    @Override
    public DeleteSpec.ComparisonSpec<K, V> ifEquals()
    {
        this.equal = true;
        return this;
    }

    @Override
    public DeleteSpec.ComparisonSpec<K, V> ifNotEquals()
    {
        this.equal = false;
        return this;
    }

    @Override
    public DeleteSpec<K, V> value(V value)
    {
        this.comparison = CompareCondition.ComparisonFunction.VALUE;
        this.value = value;
        return this;
    }

    @Override
    public DeleteSpec<K, V> digest(String hex16)
    {
        this.comparison = CompareCondition.ComparisonFunction.DIGEST;
        this.value = null;
        this.digest = hex16;
        return this;
    }

    /**
     * Create a {@link CompareCondition} based on the configured comparison type and value.
     *
     * @param serializer serializer function to serialize the value for by-value comparison, must not be {@literal null}.
     * @return a {@link CompareCondition} or {@literal null} if no comparison (i.e. ALWAYS) is configured.
     */
    public @Nullable CompareCondition toCompareCondition(Function<V, byte[]> serializer)
    {
        if (comparison == null) {
            return null;
        }
        return switch (comparison) {
            case VALUE -> {
                Assert.notNull(value, "Value must not be null");
                yield equal ? CompareCondition.ifEquals(serializer.apply(value))
                        : CompareCondition.ifNotEquals(serializer.apply(value));
            }
            case DIGEST -> {
                Assert.notNull(digest, "Digest must not be null");
                yield equal ? CompareCondition.ifDigestEquals(this.digest) : CompareCondition.ifDigestNotEquals(this.digest);
            }
        };
    }
}
