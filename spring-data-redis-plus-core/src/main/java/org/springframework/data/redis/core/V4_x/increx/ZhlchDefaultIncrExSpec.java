package org.springframework.data.redis.core.V4_x.increx;

import com.zhlch.log.exception.AfterExceptionLogException;
import io.lettuce.core.IncrexArgs;
import io.lettuce.core.IncrexFloatArgs;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.util.Assert;

import static com.zhlch.util.NumUtil.round;
import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;
import static org.springframework.data.redis.core.V4_x.types.ExpirationUtil.isPrecise;

/**
 * @author zhlch
 * @date 2026/11/26
 */
@Slf4j
@NoArgsConstructor
public class ZhlchDefaultIncrExSpec<V extends Number> implements ZhlchIncrExSpec<V>
{
    private @Nullable V delta;

    @Getter
    private @Nullable V lbound;
    @Getter
    private @Nullable V ubound;
    private boolean saturate;

    private @Nullable Expiration expiration;
    private boolean enx;

    @Override
    public ZhlchIncrExSpec<V> always()
    {
        delta = null;
        lbound = null;
        ubound = null;
        saturate = false;

        expiration = null;
        enx = false;
        return this;
    }

    @Override
    public ZhlchIncrExSpec<V> incrBy(V delta)
    {
        this.delta = delta;
        return this;
    }

    @Override
    public ZhlchIncrExSpec<V> bounds(@Nullable V lbound, @Nullable V ubound, boolean saturate)
    {
        this.lbound = lbound;
        this.ubound = ubound;
        this.saturate = saturate;
        return this;
    }

    @Override
    public ZhlchIncrExSpec<V> expiration(Expiration expiration, boolean enx)
    {
        this.expiration = expiration;
        this.enx = enx;
        return this;
    }

    @Override
    public ZhlchIncrExSpec<V> persist()
    {
        this.expiration = Expiration.persistent();
        this.enx = false;
        return this;
    }

    public IncrexArgs toIncrexArgs(Class<V> vCls)
    {
        IncrexArgs increxArgs = new IncrexArgs();
        V delta = getDelta(vCls);
        Assert.isTrue(vCls.isInstance(delta), "Delta is not an instance of " + vCls.getSimpleName());

        if (lbound != null && ubound != null) {
            Assert.isTrue(lbound.longValue() <= ubound.longValue(),
                    "Lbound can't be more than ubound");
        }
        if (lbound != null) {
            Assert.isTrue(vCls.isInstance(lbound), "Lbound is not an instance of " + vCls.getSimpleName());
            increxArgs.lbound(lbound.longValue());
        }
        if (ubound != null) {
            Assert.isTrue(vCls.isInstance(ubound), "Ubound is not an instance of " + vCls.getSimpleName());
            increxArgs.ubound(ubound.longValue());
        }
        if (saturate) {
            if (lbound != null || ubound != null) {
                increxArgs.saturate();
            } else {
                log.warn("Saturate, increx arg, is ignored, because both lbound and ubound are null.");
                saturate = false;
            }
        }

        // If delta is 0, it may also have an effect as long as the argument, enx, is set.
        // (At present, the other commands do not have argument, enx.)
        // delta 为 0 时，也可能有作用，只要设置了参数 enx (此参数目前在别的命令中没有)
        if (delta.longValue() == 0 && !saturate) {
            if (expiration == null) {
                log.warn("Increx is useless, because delta is 0.");
            } else {
                if (expiration.isPersistent() || !enx) {
                    log.warn("Increx is useless, because delta is 0 and (enx is false or " +
                            "expiration is persistent). If you want to persist a key, you can use the command, persist.");
                }
            }
        }

        if (expiration != null) {
            Assert.isTrue(!expiration.isKeepTtl(), "The command, increx, does not have the argument, keepttl.");

            if (expiration.isPersistent()) {
                increxArgs.persist();
                if (enx) {
                    log.warn("Enx, increx argument, is ignored, because CANNOT use both persist and enx.");
                }
            } else {
                if (!isPrecise(expiration)) {
                    if (!expiration.isUnixTimestamp()) {
                        increxArgs.ex(expiration.getExpirationTimeInSeconds());
                    } else {
                        increxArgs.exAt(expiration.getExpirationTimeInSeconds());
                    }
                } else  {
                    if (!expiration.isUnixTimestamp()) {
                        increxArgs.px(expiration.getExpirationTimeInMilliseconds());
                    } else {
                        increxArgs.pxAt(expiration.getExpirationTimeInMilliseconds());
                    }
                }
                if (enx) {
                    increxArgs.enx();
                }
            }
        } else {
            if (enx) {
                log.warn("Enx, increx arg, is ignored, because expiration is null.");
            }
        }
        return increxArgs;
    }

    /**
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    public IncrexFloatArgs toIncrexFloatArgs(Class<V> vCls)
    {
        IncrexFloatArgs increxArgs = new IncrexFloatArgs();
        V delta = getDelta(vCls);
        Assert.isTrue(vCls.isInstance(delta), "Delta is not an instance of " + vCls.getSimpleName());

        if (lbound != null && ubound != null) {
            Assert.isTrue(lbound.doubleValue() <= ubound.doubleValue(),
                    "Lbound can't be more than ubound.");
        }
        if (lbound != null) {
            Assert.isTrue(vCls.isInstance(lbound), "Lbound is not an instance of " + vCls.getSimpleName());
            increxArgs.lbound(lbound.doubleValue());
        }
        if (ubound != null) {
            Assert.isTrue(vCls.isInstance(ubound), "Ubound is not an instance of " + vCls.getSimpleName());
            increxArgs.ubound(ubound.doubleValue());
        }
        if (saturate) {
            if (lbound != null || ubound != null) {
                increxArgs.saturate();
            } else {
                log.warn("Saturate, increxByFloat argument, is ignored, because both lbound and ubound are null.");
                saturate = false;
            }
        }

        // If delta is 0, it may also have an effect as long as the argument, enx, is set.
        // (At present, the other commands do not have argument, enx.)
        // delta 为 0 时，也可能有作用，只要设置了参数 enx (此参数目前在别的命令中没有)
        if (delta.doubleValue() == 0 && !saturate) {
            if (expiration == null) {
                log.warn("IncrexByFloat is useless, because delta is 0.");
            } else {
                if (expiration.isPersistent() || !enx) {
                    log.warn("IncrexByFloat is useless, because delta is 0 and (enx is false or " +
                            "expiration is persistent). If you want to persist a key, you can use the command, persist.");
                }
            }
        }

        if (expiration != null) {
            Assert.isTrue(!expiration.isKeepTtl(), "The command, increx, does not have the argument, keepttl.");

            if (expiration.isPersistent()) {
                increxArgs.persist();
                if (enx) {
                    log.warn("Enx, increxByFloat argument, is ignored, because CANNOT use both persist and enx.");
                }
            } else {
                if (!isPrecise(expiration)) {
                    if (!expiration.isUnixTimestamp()) {
                        increxArgs.ex(expiration.getExpirationTimeInSeconds());
                    } else {
                        increxArgs.exAt(expiration.getExpirationTimeInSeconds());
                    }
                } else  {
                    if (!expiration.isUnixTimestamp()) {
                        increxArgs.px(expiration.getExpirationTimeInMilliseconds());
                    } else {
                        increxArgs.pxAt(expiration.getExpirationTimeInMilliseconds());
                    }
                }
                if (enx) {
                    increxArgs.enx();
                }
            }
        } else {
            if (enx) {
                log.warn("Enx, increxByFloat argument, is ignored, because expiration is null.");
            }
        }
        return increxArgs;
    }

    @SuppressWarnings("unchecked")
    public V getDelta(Class<V> vCls)
    {
        if (vCls == Integer.class) {
            return delta = delta == null ? (V) Integer.valueOf(1) : delta;
        } else if (vCls == Long.class) {
            return delta = delta == null ? (V) Long.valueOf(1) : delta;
        } else if (vCls == Double.class) {
            return delta = delta == null ? (V) Double.valueOf(1) : delta;
        } else if (vCls == Float.class) {
            return delta = delta == null ? (V) Float.valueOf(1) : delta;
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "vCls must be int, long, double or float! vCls=%s", vCls.getSimpleName()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    public long getLongDelta()
    {
        assertDeltaNotNull(delta);
        if (delta instanceof Integer || delta instanceof Long) {
            return delta.longValue();
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "Delta must be int or long! delta.getClass()=%s", delta.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    /**
     * @deprecated <pre> Please use integer class type, like int or long, to avoid the problem of accuracy.
     * (You can show the value divided by 10^n)</pre>
     * <pre> 请使用整数类型(展示数值时除以10^n)，避免精度问题</pre>
     */
    @Deprecated
    @SuppressWarnings("unchecked")
    public double getDoubleDelta()
    {
        assertDeltaNotNull(delta);
        if (delta instanceof Double) {
            if (doubleDecimalPlaces != null) {
                delta = (V) (Double) round(delta, doubleDecimalPlaces);
            }
            return (Double) delta;
        } else if (delta instanceof Float) {
            // Calling round() is to avoid the inaccuracy of float to double. Because the sufficient places of float
            // is only 6-7, Zhlch decided to round the float, delta, to 2 decimal places.
            // 避免 float to double 的误差 (因为 float 有效位数只有6-7位，所以设定死只保留2位小数)
            return round(delta, 2);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "Delta must be double or float! delta.getClass()=%s", delta.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    private Integer doubleDecimalPlaces;

    /**
     * @param doubleDecimalPlaces The default, null, means no limit. 默认为 null，不限制
     * <pre> If the generic type is Double, round to n decimal places.
     * (If value < 0, n is equivalent to sufficient places.)</pre>
     * <pre> 当泛型类型为 Double 时，保留n位小数 (若值小于0.1会顺延，.0/.00部分不算位数，此时n等同于有效位数)</pre>
     */
    public ZhlchDefaultIncrExSpec(Integer doubleDecimalPlaces)
    {
        if (doubleDecimalPlaces != null) {
            Assert.isTrue(doubleDecimalPlaces > 0 && doubleDecimalPlaces <= 15,
                    String.format("doubleDecimalPlaces=%s must > 0 and <= 15.", doubleDecimalPlaces));
        }
        this.doubleDecimalPlaces = doubleDecimalPlaces;
    }

    // @Contract("null -> fail")  // @Contract since 3.4
    private void assertDeltaNotNull(V delta)
    {
        Assert.notNull(delta, "You should set arguments and call toIncrexArgs() or toIncrexFloatArgs() first.\n" +
                "设置好参数后，需先调 toIncrexArgs() 或 toIncrexFloatArgs() 后，再调本方法！");
    }

    V getDelta()
    {
        assertDeltaNotNull(delta);
        return delta;
    }

    // public static ZhlchDefaultIncrExSpec<Integer> genericLongToInt(ZhlchDefaultIncrExSpec<Long> zhlchIncrExSpec)
    // {
    //     return new ZhlchDefaultIncrExSpec<>(longToIntMaybeNull(zhlchIncrExSpec.delta),
    //             longToIntMaybeNull(zhlchIncrExSpec.lbound), longToIntMaybeNull(zhlchIncrExSpec.ubound),
    //             zhlchIncrExSpec.saturate, zhlchIncrExSpec.expiration, zhlchIncrExSpec.enx);
    // }
    //
    // public ZhlchDefaultIncrExSpec() {}
    //
    // private ZhlchDefaultIncrExSpec(@Nullable V delta, @Nullable V lbound, @Nullable V ubound, boolean saturate,
    //                                @Nullable Expiration expiration, boolean enx)
    // {
    //     this.delta = delta;
    //     this.lbound = lbound;
    //     this.ubound = ubound;
    //     this.saturate = saturate;
    //     this.expiration = expiration;
    //     this.enx = enx;
    // }
}
