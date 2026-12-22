package org.springframework.data.redis.core.V3_4.expire;

import lombok.Getter;
import org.springframework.util.ObjectUtils;

import java.util.Objects;

/**
 * Expiration options for Expiation updates. (from spring-data-redis 3.5)
 * @date 2026/12/8
 * @since 3.5
 */
public class ExpirationOptions
{
    private static final ExpirationOptions NONE = new ExpirationOptions(ExpirationOptions.Condition.ALWAYS);
    @Getter
    private final ExpirationOptions.Condition condition;

    ExpirationOptions(ExpirationOptions.Condition condition)
    {
        this.condition = condition;
    }

    /**
     * @return an empty expiration options object.
     */
    public static ExpirationOptions none()
    {
        return NONE;
    }

    /**
     * @return builder for creating {@code FieldExpireOptionsBuilder}.
     */
    public static ExpirationOptions.ExpirationOptionsBuilder builder()
    {
        return new ExpirationOptions.ExpirationOptionsBuilder();
    }

    @Override
    public boolean equals(Object o)
    {
        if (o == this) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ExpirationOptions that = (ExpirationOptions) o;
        return ObjectUtils.nullSafeEquals(this.condition, that.condition);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(condition);
    }

    /**
     * Builder to build {@link ExpirationOptions}
     */
    public static class ExpirationOptionsBuilder
    {
        private ExpirationOptions.Condition condition = ExpirationOptions.Condition.ALWAYS;

        private ExpirationOptionsBuilder() {}

        /**
         * Apply to fields that have no expiration.
         */
        // @Contract("-> this")  // @Contract since 3.4
        public ExpirationOptions.ExpirationOptionsBuilder nx()
        {
            this.condition = ExpirationOptions.Condition.NX;
            return this;
        }

        /**
         * Apply to fields that have an existing expiration.
         */
        // @Contract("-> this")  // @Contract since 3.4
        public ExpirationOptions.ExpirationOptionsBuilder xx()
        {
            this.condition = ExpirationOptions.Condition.XX;
            return this;
        }

        /**
         * Apply to fields when the new expiration is greater than the current one.
         */
        // @Contract("-> this")  // @Contract since 3.4
        public ExpirationOptions.ExpirationOptionsBuilder gt()
        {
            this.condition = ExpirationOptions.Condition.GT;
            return this;
        }

        /**
         * Apply to fields when the new expiration is lower than the current one.
         */
        // @Contract("-> this")  // @Contract since 3.4
        public ExpirationOptions.ExpirationOptionsBuilder lt()
        {
            this.condition = ExpirationOptions.Condition.LT;
            return this;
        }

        public ExpirationOptions build()
        {
            return condition == ExpirationOptions.Condition.ALWAYS ? NONE : new ExpirationOptions(condition);
        }

    }

    /**
     * Conditions to apply when changing expiration.
     */
    public enum Condition
    {
        /**
         * Always apply expiration.
         */
        ALWAYS,

        /**
         * Set expiration only when the field has no expiration.
         */
        NX,

        /**
         * Set expiration only when the field has an existing expiration.
         */
        XX,

        /**
         * Set expiration only when the new expiration is greater than current one.
         */
        GT,

        /**
         * Set expiration only when the new expiration is greater than current one.
         */
        LT
    }
}
