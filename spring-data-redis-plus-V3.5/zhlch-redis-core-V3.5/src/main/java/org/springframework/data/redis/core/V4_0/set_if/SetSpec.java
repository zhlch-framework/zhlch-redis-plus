package org.springframework.data.redis.core.V4_0.set_if;

import org.springframework.data.redis.core.types.Expiration;

import java.time.Duration;

/**
 * Steps for configuring a SET operation. (from spring-data-redis 4.1)
 * @param <K> key type.
 * @param <V> value type.
 * @date 2026/12/3
 * @since 4.1
 */
public interface SetSpec<K, V>
{
    /**
     * Set the key unconditionally.
     *
     * @return this builder.
     */
    SetSpec<K, V> always();

    /**
     * Set the key if it does not exist.
     *
     * @return this builder.
     */
    SetSpec<K, V> ifAbsent();

    /**
     * Set the key if it exists.
     *
     * @return this builder.
     */
    SetSpec<K, V> ifPresent();

    /**
     * Configure to set the value only if the value matches the given value or digest.
     *
     * @return a {@link SetSpec.ComparisonSpec} to specify the value or digest to compare against.
     */
    SetSpec.ComparisonSpec<K, V> ifEquals();

    /**
     * Configure to set the value only if the value does not match the given value or digest.
     *
     * @return a {@link SetSpec.ComparisonSpec} to specify the value or digest to compare against.
     */
    SetSpec.ComparisonSpec<K, V> ifNotEquals();

    /**
     * Retain the existing TTL associated with the key.
     *
     * @return this builder.
     */
    SetSpec<K, V> keepTtl();

    /**
     * Set the key to expire after the given duration.
     *
     * @param timeout the duration after which the key expires.
     * @return this builder.
     */
    default SetSpec<K, V> expire(Duration timeout)
    {
        return expiration(Expiration.from(timeout));
    }

    /**
     * Set the key with the given expiration.
     *
     * @param expiration the expiration to apply.
     * @return this builder.
     */
    SetSpec<K, V> expiration(Expiration expiration);

    /**
     * Steps to customize value or digest comparison for conditional set operations.
     *
     * @param <K> key type.
     * @param <V> value type.
     */
    interface ComparisonSpec<K, V>
    {
        /**
         * Configure value comparison for conditional set operations.
         *
         * @param value the value to compare against.
         * @return the previously used {@code SetSpec}.
         */
        SetSpec<K, V> value(V value);

        /**
         * Configure digest comparison for conditional set operations.
         *
         * @param hex16 hex representation of the digest to compare against. Can be obtained through Redis' {@code DIGEST}
         *              command.
         * @return the previously used {@code SetSpec}.
         */
        SetSpec<K, V> digest(String hex16);
    }
}
