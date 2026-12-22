package org.springframework.data.redis.core.V4_0.delex_if;

/**
 * Steps for configuring a DELETE operation. (from spring-data-redis 4.1)
 * @param <K> key type.
 * @param <V> value type.
 * @date 2026/12/3
 * @since 4.1
 */
public interface DeleteSpec<K, V>
{
    /**
     * Delete the key unconditionally.
     *
     * @return this builder.
     */
    DeleteSpec<K, V> always();

    /**
     * Configure deletion only if the value matches the given value or digest.
     *
     * @return a {@link ComparisonSpec} to specify the value or digest to compare against.
     */
    ComparisonSpec<K, V> ifEquals();

    /**
     * Configure deletion only if the value does not match the given value or digest.
     *
     * @return a {@link ComparisonSpec} to specify the value or digest to compare against.
     */
    ComparisonSpec<K, V> ifNotEquals();

    /**
     * Steps to customize value or digest comparison for conditional delete operations.
     *
     * @param <K> key type.
     * @param <V> value type.
     */
    interface ComparisonSpec<K, V>
    {
        /**
         * Configure value comparison for conditional delete operations.
         *
         * @param value the value to compare against.
         * @return the previously used {@code DeleteSpec}.
         */
        DeleteSpec<K, V> value(V value);

        /**
         * Configure digest comparison for conditional delete operations.
         *
         * @param hex16 hex representation of the digest to compare against. Can be obtained through Redis' {@code DIGEST}
         *          command.
         * @return the previously used {@code DeleteSpec}.
         */
        DeleteSpec<K, V> digest(String hex16);
    }
}
