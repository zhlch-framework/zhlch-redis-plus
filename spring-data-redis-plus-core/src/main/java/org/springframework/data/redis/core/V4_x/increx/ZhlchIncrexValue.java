package org.springframework.data.redis.core.V4_x.increx;

import com.zhlch.log.exception.AfterExceptionLogException;
import io.lettuce.core.IncrexValue;
import jakarta.annotation.Nullable;
import lombok.Value;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

import static com.zhlch.util.NumUtil.*;
import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;
import static com.zhlch.util.ObjUtil.requireTrueLegalArgument;

/**
 * Calculate if reach bound or saturate this time. 计算 increx 命令后是否达到界限与是否 saturate
 * @author zhlch
 * @date 2026/11/27
 */
@Slf4j
@Value
@NonFinal
public class ZhlchIncrexValue<V extends Number>
{
    V value;
    V increment;

    V delta;
    @Nullable V lbound;
    @Nullable V ubound;

    public static ZhlchIncrexValue<Integer> genricLongToInt(
            IncrexValue<Long> increxValue, ZhlchDefaultIncrExSpec<Integer> zhlchIncrExSpec)
    {
        return new ZhlchIncrexValue<>(new IncrexValue<>(
                longToInt(increxValue.getValue()), longToInt(increxValue.getIncrement())
        ), zhlchIncrExSpec);
    }

    public static ZhlchIncrexValue<Integer> genricLongToInt(IncrexValue<Long> increxValue, int delta)
    {
        return new ZhlchIncrexValue<>(new IncrexValue<>(
                longToInt(increxValue.getValue()), longToInt(increxValue.getIncrement())
        ), delta, null, null);
    }

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public static ZhlchIncrexValue<Float> genricDoubleToFloat(
            IncrexValue<Double> increxValue, ZhlchDefaultIncrExSpec<Float> zhlchIncrExSpec)
    {
        return new ZhlchIncrexValue<>(new IncrexValue<>(
                doubleToFloat(increxValue.getValue()), doubleToFloat(increxValue.getIncrement())
        ), zhlchIncrExSpec);
    }

    /**
     * incrExByFloat() only rounds to 2 decimal places. 只保留2位小数
     * @deprecated <pre> The accuracy of float is not enough. Float only has 6-7 sufficient places.</pre>
     * <pre> float 精度不够，只有6-7位有效位数</pre>
     */
    @Deprecated
    public static ZhlchIncrexValue<Float> genricDoubleToFloat(IncrexValue<Double> increxValue, float delta)
    {
        return new ZhlchIncrexValue<>(new IncrexValue<>(
                doubleToFloat(increxValue.getValue()), doubleToFloat(increxValue.getIncrement())
        ), delta, null, null);
    }

    public ZhlchIncrexValue(IncrexValue<V> increxValue, ZhlchDefaultIncrExSpec<V> zhlchIncrExSpec)
    {
        this(increxValue, zhlchIncrExSpec.getDelta(), zhlchIncrExSpec.getLbound(), zhlchIncrExSpec.getUbound());
    }

    public ZhlchIncrexValue(IncrexValue<V> increxValue, V delta, @Nullable V lbound, @Nullable V ubound)
    {
        value = increxValue.getValue();
        increment = increxValue.getIncrement();
        this.delta = delta;
        this.lbound = lbound;
        this.ubound = ubound;

        requireTrueLegalArgument(value.getClass() == increment.getClass() && value.getClass() == this.delta.getClass()
                        && (this.lbound == null || value.getClass() == this.lbound.getClass())
                        && (this.ubound == null || value.getClass() == this.ubound.getClass()),
                () -> "All fields should have the same class type. 所有成员变量的类型必须一致！");
        requireTrueLegalArgument(value instanceof Integer || value instanceof Long || value instanceof Double
                || value instanceof Float, () -> String.format("In deltaMinusIncrement(), " +
                "value.getClass()=%s must be one of int, long, double or float!", value.getClass()
        ));

        // After executed the command, increx, call this constructor. Therefore, check 2 special situation here
        // when the argument, saturate, is set. (It is probable wrong status, because oldValue is out of bound.)
        // 执行 increx 命令后，都会执行这个构造函数，所以在这里检查 saturate 时的2种特殊情况(很可能是错误状态，因为旧值超过了上下限)
        if ((this.delta.doubleValue() >= 0 && increment.doubleValue() < 0)
                || (this.delta.doubleValue() <= 0 && increment.doubleValue() > 0))
        {
            log.warn("{}delta and increment have different sign! {}" +
                            "{}delta 和返回值 increment 一正一负！{}" +
                            "For example, del [key]; increx [key] byint 2 ubound -1 saturate\n" +
                            "oldValue 0 > lbound -1, increment -1, delta 2",
                    ENGLISH_WARN_TEXT1, ENGLISH_WARN_TEXT2, CHINESE_WARN_TEXT1, CHINESE_WARN_TEXT2);
        }
        else if ((this.delta.doubleValue() > 0 && increment.doubleValue() > this.delta.doubleValue())
                || (this.delta.doubleValue() < 0 && increment.doubleValue() < this.delta.doubleValue()))
        {
            log.warn("{}abs(increment) is more than abs(delta)! {}" +
                            "{}increment 的绝对值大于 delta！{}" +
                            "For example, del [key]; increx [key] byint 2 lbound 3 saturate\n" +
                            "oldValue 0 < lbound 3, abs(increment) 3 > abs(delta) 2",
                    ENGLISH_WARN_TEXT1, ENGLISH_WARN_TEXT2, CHINESE_WARN_TEXT1, CHINESE_WARN_TEXT2);
        }
    }

    private static final String ENGLISH_WARN_TEXT1 = "When use increx with argument saturate, ";
    private static final String ENGLISH_WARN_TEXT2 = "That means old value is out of lbound or ubound.\n" +
            "Please considering that if it makes sense of your scenarios, " +
            "because it does NOT make sense of rate limiting or inventory calculation!\n";
    private static final String CHINESE_WARN_TEXT1 = "当使用 Redis increx 命令及其参数 saturate 时，";
    private static final String CHINESE_WARN_TEXT2 = "这说明旧值超过了上下限！\n" +
            "请思考这在你的场景中是否正确，因为限流和库存计算场景都不会出现这个情况！\n";

    /**
     * @return Return: If reach any bound. 是否达到下限或上限
     */
    public boolean isReachingBound()
    {
        return isReachingLbound() || isReachingUbound();
    }

    /**
     * @return Return: If reach lower bound. 是否达到下限
     */
    public boolean isReachingLbound()
    {
        return lbound != null && isGenericAMoreThanOrEqualToB(lbound, getExpectValue(), false);
    }

    private V getExpectValue()
    {
        return increment.doubleValue() != 0 ? value : genericNumPlus(value, delta);
    }

    /**
     * @return Return: If reach upper bound. 是否达到上限
     */
    public boolean isReachingUbound()
    {
        return ubound != null && isGenericAMoreThanOrEqualToB(getExpectValue(), ubound, false);
    }

    /**
     * @return <pre> Only when use argument, saturate, it may return true.</pre>
     * <pre> 当使用参数 saturate 时，才可能返回 true (这里不管是否已经达到上下限)</pre>
     */
    public boolean isThisTimeSaturate()
    {
        return increment.doubleValue() != 0 && deltaMinusIncrement().doubleValue() != 0;
    }

    @SuppressWarnings("unchecked")
    public V deltaMinusIncrement()
    {
        // Jdk8-17 can only use the following code.
        if (delta instanceof Integer) {
            return (V) (Integer) ((Integer) delta - (Integer) increment);
        } else if (delta instanceof Long) {
            return (V) (Long) ((Long) delta - (Long) increment);
        } else if (delta instanceof Double) {
            return (V) (Double) ((Double) delta - (Double) increment);
        } else if (delta instanceof Float) {
            return (V) (Float) ((Float) delta - (Float) increment);
        } else {
            Exception e = new IllegalArgumentException(String.format("In deltaMinusIncrement(), " +
                    "delta.getClass()=%s must be one of int, long, double or float!", delta.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }

        // // Jdk21+ can use the following code.
        // switch (delta) {
        //     case Integer i -> {
        //         return (V) (Integer) ((Integer) delta - (Integer) increment);
        //     }
        //     case Long l -> {
        //         return (V) (Long) ((Long) delta - (Long) increment);
        //     }
        //     case Double v -> {
        //         return (V) (Double) ((Double) delta - (Double) increment);
        //     }
        //     case Float v -> {
        //         return (V) (Float) ((Float) delta - (Float) increment);
        //     }
        //     default -> {
        //         Exception e = new IllegalArgumentException(String.format("In deltaMinusIncrement(), " +
        //                 "delta.getClass()=%s must be one of int, long, double or float!", delta.getClass()
        //         ));
        //         exceptionLogAndThrow(log, e);
        //         throw new AfterExceptionLogException(e);
        //     }
        // }
    }
}
