package org.springframework.data.redis.core.V4_0.set_if;

import jakarta.annotation.Nullable;
import org.springframework.data.redis.core.V4_0.CompareCondition;

/**
 * Condition for SET command. (from spring-boot-redis 4.1)
 * @date 2026/12/3
 * @since 4.1
 */
public record SetCondition(KeyCondition keyCondition, @Nullable CompareCondition compareCondition)
{
    private static final SetCondition UPSERT = new SetCondition(KeyCondition.upsert());
    private static final SetCondition IF_PRESENT = new SetCondition(KeyCondition.ifPresent());
    private static final SetCondition IF_ABSENT = new SetCondition(KeyCondition.ifAbsent());

    private SetCondition(KeyCondition keyCondition)
    {
        this(keyCondition, null);
    }

    private SetCondition(CompareCondition compareCondition)
    {
        this(KeyCondition.UPSERT, compareCondition);
    }

    /**
     * Create or update a key. Does not add {@code XX} or {@code NX} conditions to the {@code SET} command.
     */
    public static SetCondition upsert()
    {
        return UPSERT;
    }

    /**
     * Perform the {@code SET} operation only if the key is present using the {@code XX} condition.
     */
    public static SetCondition ifPresent()
    {
        return IF_PRESENT;
    }

    /**
     * Perform the {@code SET} operation only if the key is absent using the {@code NX} condition.
     */
    public static SetCondition ifAbsent()
    {
        return IF_ABSENT;
    }

    /**
     * Perform the {@code SET} operation only if the value at the key equals the {@code expectedValue} using the
     * {@code IFEQ} condition.
     */
    public static SetCondition ifEquals(byte[] expectedValue)
    {
        return new SetCondition(CompareCondition.ifEquals(expectedValue));
    }

    /**
     * Perform the {@code SET} operation only if the value at the key does not equal the {@code expectedValue} using the
     * {@code IFNE} condition.
     */
    public static SetCondition ifNotEquals(byte[] expectedValue)
    {
        return new SetCondition(CompareCondition.ifNotEquals(expectedValue));
    }

    /**
     * Perform the {@code SET} operation only if the value digest value equals {@code digest} using the {@code IFDEQ}
     * condition.
     */
    public static SetCondition ifDigestEquals(String digest)
    {
        return new SetCondition(CompareCondition.ifDigestEquals(digest));
    }

    /**
     * Perform the {@code SET} operation only if the value digest value does not equal {@code digest} using the
     * {@code IFDNE} condition.
     */
    public static SetCondition ifDigestNotEquals(String digest)
    {
        return new SetCondition(CompareCondition.ifDigestNotEquals(digest));
    }

    /**
     * Condition for {@code SET} command key presence.
     */
    public enum KeyCondition
    {
        /**
         * Do not set any additional command argument.
         */
        UPSERT,

        /**
         * {@code XX}
         */
        IF_PRESENT,

        /**
         * {@code NX}
         */
        IF_ABSENT;

        /**
         * Do not set any additional command argument.
         */
        public static KeyCondition upsert()
        {
            return UPSERT;
        }

        /**
         * Perform the {@code SET} operation only if the key is present using the {@code XX} condition.
         */
        public static KeyCondition ifPresent()
        {
            return IF_PRESENT;
        }

        /**
         * Perform the {@code SET} operation only if the key is absent using the {@code NX} condition.
         */
        public static KeyCondition ifAbsent()
        {
            return IF_ABSENT;
        }
    }
}
