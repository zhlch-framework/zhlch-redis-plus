package org.springframework.data.redis.core.V4_0;

import lombok.Getter;
import org.springframework.util.Assert;

/**
 * For redis operations such as set and delex. (from spring-data-redis 4.1)
 * @date 2026/12/3
 * @since 4.1
 */
public class CompareCondition
{
    private final CompareCondition.ComparisonFunction function;

    @Getter
    private final CompareCondition.ComparisonOperator operator;

    @Getter
    private final CompareCondition.Value value;

    private CompareCondition(CompareCondition.ComparisonFunction function,
                             CompareCondition.ComparisonOperator operator, byte[] value)
    {
        this(function, operator, new CompareCondition.BytesValue(value));
    }

    private CompareCondition(CompareCondition.ComparisonFunction function, CompareCondition.ComparisonOperator operator,
                             CompareCondition.Value value)
    {
        this.function = function;
        this.operator = operator;
        this.value = value;
    }

    /**
     * Create a new {@link CompareCondition} for value comparison matching if the key value equals the given
     * {@code value}.
     *
     * @param value the comparison value.
     * @return the new {@link CompareCondition}.
     */
    public static CompareCondition ifEquals(byte[] value)
    {
        return new CompareCondition(CompareCondition.ComparisonFunction.value(),
                CompareCondition.ComparisonOperator.equals(), value);
    }

    /**
     * Create a new {@link CompareCondition} for value comparison matching if the key value does not equal the given
     * {@code value}.
     *
     * @param value the comparison value.
     * @return the new {@link CompareCondition}.
     */
    public static CompareCondition ifNotEquals(byte[] value)
    {
        return new CompareCondition(ComparisonFunction.value(), CompareCondition.ComparisonOperator.notEquals(), value);
    }

    /**
     * Create a new {@link CompareCondition} for {@code digest} comparison matching if the key value equals the given
     * {@code hex16Digest}.
     *
     * @param hex16Digest the value digest in hexadecimal format. Obtained via Redis {@code DIGEST} command.
     * @return the new {@link CompareCondition}.
     * @see <a href="https://redis.io/commands/digest">Redis Documentation: DIGEST</a>
     */
    public static CompareCondition ifDigestEquals(String hex16Digest)
    {
        return new CompareCondition(CompareCondition.ComparisonFunction.digest(),
                CompareCondition.ComparisonOperator.equals(), new CompareCondition.DigestValue(hex16Digest));
    }

    /**
     * Create a new {@link CompareCondition} for {@code digest} comparison matching if the key value does not equal the
     * given {@code hex16Digest}.
     *
     * @param hex16Digest the value digest in hexadecimal format. Obtained via Redis {@code DIGEST} command.
     * @return the new {@link CompareCondition}.
     * @see <a href="https://redis.io/commands/digest">Redis Documentation: DIGEST</a>
     */
    public static CompareCondition ifDigestNotEquals(String hex16Digest)
    {
        return new CompareCondition(CompareCondition.ComparisonFunction.digest(),
                CompareCondition.ComparisonOperator.notEquals(), new CompareCondition.DigestValue(hex16Digest));
    }

    public CompareCondition.ComparisonFunction getComparison()
    {
        return function;
    }

    /**
     * Predicate types.
     */
    public enum ComparisonOperator
    {
        EQUALS, NOT_EQUALS;

        /**
         * Equals comparison operator.
         */
        public static CompareCondition.ComparisonOperator equals()
        {
            return EQUALS;
        }

        /**
         * Not-equals (i.e. inequality) comparison operator.
         */
        public static CompareCondition.ComparisonOperator notEquals()
        {
            return NOT_EQUALS;
        }
    }

    /**
     * Comparison type for {@code DELEX} and {@code SET} command.
     */
    public enum ComparisonFunction
    {
        VALUE, DIGEST;

        /**
         * By-value comparison {@code IFEQ}, {@code IFNE}.
         */
        public static CompareCondition.ComparisonFunction value()
        {
            return VALUE;
        }

        /**
         * By-digest comparison {@code IFDEQ}, {@code IFDNE}.
         */
        public static CompareCondition.ComparisonFunction digest()
        {
            return DIGEST;
        }
    }

    /**
     * Value abstraction to capture a value or digest preserving its internal representation. A value can be represented
     * as a byte array or a {@link #toString()}.
     */
    public interface Value
    {
        /**
         * @return the value as byte array.
         */
        byte[] asBytes();
    }

    private record BytesValue(byte[] value) implements CompareCondition.Value
    {
        BytesValue {
            Assert.notNull(value, "Value must not be null");
        }

        @Override
        public byte[] asBytes() {
            return value;
        }

        @Override
        public String toString() {
            return new String(asBytes());
        }
    }

    private record DigestValue(String digest) implements CompareCondition.Value
    {
        DigestValue {
            Assert.notNull(digest, "Digest must not be null");
        }

        @Override
        public byte[] asBytes() {
            return digest.getBytes();
        }

        @Override
        public String toString() {
            return digest;
        }
    }
}
