package com.zhlch.util;

import com.zhlch.log.exception.AfterExceptionLogException;
import com.zhlch.log.exception.sys.illegal.IllegalSysArgumentException;
import jakarta.annotation.Nullable;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;
import static com.zhlch.util.ObjUtil.requireTrueLegalArgument;

/** 数字类型转换工具类 (丢失精度默认警告，小类型整数部分存不下默认抛异常)
 * @author zhlch
 * @date 2026/11/27
 */
@Slf4j
@SuppressWarnings("unused")
public class NumUtil
{
    public static Object objParseNum(Object numObj)
    {
        return numObj instanceof String ? parseNum((String) numObj) : numObj;
    }

    public static Object parseNum(String numStr)
    {
        try {
            double doubleNum = Double.parseDouble(numStr);
            try {
                return Long.parseLong(numStr);
            } catch (NumberFormatException e) {
                return doubleNum;
            }
        } catch (NumberFormatException e) {
            return numStr;
        }
    }

    public static boolean isInstanceOfDecimal(Number num)
    {
        return num instanceof Double || num instanceof Float;
    }

    public static double abs(double doubleValue)
    {
        return doubleValue > 0 ? doubleValue : -doubleValue;
    }

    /** <pre>
     * eps = 1e-6 * (1 + 1e-6)
     * If a minus b is less than eps (This is for isEqual(0, num that abs(num) < 1e-6) to return true.)
     *      or
     * a and b have same first 6 effective places, return true;
     * else return false.</pre>
     * <pre> For example,
     * isEqual(10.0f, 10.0001):  a minus b < 100 * eps, return true
     *         10.0f, 10.000101            > 100               false
     *         99.0f, 99.0001              < 100               true
     *         99.0f, 99.000101            > 100               false
     *
     * isEqual(1.0f,  1.00001):  a minus b < 10 * eps,  return true
     *         1.0f,  1.0000101            > 10                false
     *         9.0f,  9.00001              < 10                true
     *         9.0f,  9.0000101            > 10                false
     *
     * isEqual(0.1f, 0.1+9e-7):  a minus b < 1 * eps,   return true
     *         0.1f, 0.10000101            > 1                 false
     *         0.9f, 0.9+9e-7              < 1                 true
     *         0.9f, 0.90000101            > 1                 false
     *
     * isEqual(0.01f, 0.01+9e-7): a minus b < 1 * eps,  return true
     *         0.01f, 0.01000101            > 1                false
     *         0.09f, 0.09+9e-7             < 1                true
     *         0.09f, 0.09000101            > 1                false
     * </pre>
     */
    public static boolean isEqual(double a, double b)
    {
        return isEqual(a, b, DOUBLE_EPS);
    }

    private static boolean isEqual(double a, double b, EPS eps)
    {
        int aExponent = getExponent(a, eps.getEffectivePlaces()), bExponent = getExponent(b, eps.getEffectivePlaces());
        int exponentSub = aExponent - bExponent;
        int epsExponent = (exponentSub > 0 ? aExponent : bExponent) + 1;
        return abs(exponentSub) <= 1 && abs(a - b) < eps.getEps() * Math.pow(10, Math.max(epsExponent, 0));
    }

    private static final EPS DOUBLE_EPS = new EPS(-15);  // double 有效数字15-16位
    private static final EPS FLOAT_EPS = new EPS(-6);  // float 有效数字6-7位

    public static boolean isEqual(float a, float b)
    {
        return isEqual(a, b, FLOAT_EPS);
    }

    public static boolean isEqual(double a, float b)
    {
        return isEqual(a, b, FLOAT_EPS);
    }

    public static boolean isEqual(float a, double b)
    {
        return isEqual(a, b, FLOAT_EPS);
    }

    public static boolean isEqual(long a, long b)
    {
        return a == b;
    }

    public static boolean isNotEqual(double a, double b)
    {
        return !isEqual(a, b);
    }

    public static boolean isNotEqual(float a, float b)
    {
        return !isEqual(a, b);
    }

    public static boolean isNotEqual(double a, float b)
    {
        return !isEqual(a, b);
    }

    public static boolean isNotEqual(float a, double b)
    {
        return !isEqual(a, b);
    }

    public static boolean isNotEqual(long a, long b)
    {
        return !isEqual(a, b);
    }

    public static <V extends Number> boolean isGenericEqual(V a, V b)
    {
        boolean isADecimal = isInstanceOfDecimal(a), isBDecimal = isInstanceOfDecimal(b),
                isAInteger = isInstanceOfInteger(a), isBInteger = isInstanceOfInteger(b);
        if (a instanceof Double && b instanceof Double) {
            return isEqual((Double) a, (Double) b);
        } else if ((isADecimal && isBDecimal) || (isADecimal && isBInteger) || (isAInteger && isBDecimal)) {
            return isEqual(a.doubleValue(), b.doubleValue(), FLOAT_EPS);
        } else if (isAInteger && isBInteger) {
            return a.longValue() == b.longValue();
        } else {
            Exception e = new IllegalArgumentException(
                    String.format("In isGenericEqual(), aClass=%s is not basic numeric type.", a.getClass())
            );
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    public static <V extends Number> boolean isNotGenericEqual(V a, V b)
    {
        return !isGenericEqual(a, b);
    }

    public static boolean isInstanceOfInteger(Number num)
    {
        return num instanceof Long || num instanceof Integer || num instanceof Short || num instanceof Byte;
    }


    /**
     * @param isInaccuracy 是否有误差(是否不精确)，如果没有误差则忽略±eps的误差
     */
    public static <V extends Number> boolean isGenericAMoreThanOrEqualToB(V a, V b, boolean isInaccuracy)
    {
        requireTrueLegalArgument(a.getClass() == b.getClass(), () -> String.format(
                "In isGenericAMoreThanOrEqualToB(), aClass=%s != bClass=%s", a.getClass(), b.getClass()
        ));
        // Jdk8-17 的写法
        if (a instanceof Double) {
            return (Double) a >= (Double) b || (isInaccuracy && isEqual((Double) a, (Double) b));
        } else if (a instanceof Float) {
            return (Float) a >= (Float) b || (isInaccuracy && isEqual((Float) a, (Float) b));
        } else if (a instanceof Long) {
            return (Long) a >= (Long) b;
        } else if (a instanceof Integer) {
            return (Integer) a >= (Integer) b;
        } else if (a instanceof Short) {
            return (Short) a >= (Short) b;
        } else if (a instanceof Byte) {
            return (Byte) a >= (Byte) b;
        } else {
            Exception e = new IllegalArgumentException(String.format("In isGenericAMoreThanOrEqualToB(), " +
                    "aClass=%s must be one of double, float, long, int, short or byte!", a.getClass())
            );
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }

        // // Jdk21+ 可使用以下代码
        // switch (a) {
        //     case Double d -> {
        //         return (Double) a >= (Double) b || (isInaccuracy && isEqual((Double) a, (Double) b));
        //     }
        //     case Float f -> {
        //         return (Float) a >= (Float) b || (isInaccuracy && isEqual((Float) a, (Float) b));
        //     }
        //     case Long l -> {
        //         return (Long) a >= (Long) b;
        //     }
        //     case Integer i -> {
        //         return (Integer) a >= (Integer) b;
        //     }
        //     case Short s -> {
        //         return (Short) a >= (Short) b;
        //     }
        //     case Byte b -> {
        //         return (Byte) a >= (Byte) b;
        //     }
        //     default -> {
        //         Exception e = new IllegalArgumentException(String.format("In isGenericAMoreThanOrEqualToB(), " +
        //                 "aClass=%s must be one of double, float, long, int, short or byte!", a.getClass())
        //         );
        //         exceptionLogAndThrow(e);
        //         throw new AfterExceptionLogException(e);
        //     }
        // }
    }

    @SuppressWarnings("unchecked")
    public static <V extends Number> V genericNumPlus(V a, V b)
    {
        requireTrueLegalArgument(a.getClass() == b.getClass(), () -> String.format(
                "In genericNumPlus(), aClass=%s != bClass=%s", a.getClass(), b.getClass()
        ));
        // Jdk8-17 的写法
        if (a instanceof Double) {
            return (V) (Double) ((Double) a + (Double) b);
        } else if (a instanceof Float) {
            return (V) (Float) ((Float) a + (Float) b);
        } else if (a instanceof Long) {
            return (V) (Long) ((Long) a + (Long) b);
        } else if (a instanceof Integer) {
            return (V) (Integer) ((Integer) a + (Integer) b);
        } else {
            Exception e = new IllegalArgumentException(String.format("In genericNumPlus(), " +
                    "aClass=%s must be one of double, float, long or int!", a.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }

        // // Jdk21+ 可使用以下代码
        // switch (a) {
        //     case Double d -> {
        //         return (V) (Double) ((Double) a + (Double) b);
        //     }
        //     case Float f -> {
        //         return (V) (Float) ((Float) a + (Float) b);
        //     }
        //     case Long l -> {
        //         return (V) (Long) ((Long) a + (Long) b);
        //     }
        //     case Integer i -> {
        //         return (V) (Integer) ((Integer) a + (Integer) b);
        //     }
        //     default -> {
        //         Exception e = new IllegalArgumentException(String.format("In genericNumPlus(), " +
        //                 "aClass=%s must be one of double, float, long or int!", a.getClass()
        //         ));
        //         exceptionLogAndThrow(e);
        //         throw new AfterExceptionLogException(e);
        //     }
        // }
    }


    public static float doubleToFloat(Double doubleValue)
    {
        if (doubleValue > Float.MAX_VALUE || doubleValue < -Float.MAX_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("double 强转为 float 整数部分存不下！doubleValue=%s", doubleValue)
            ));
        }
        return doubleValue.floatValue();
    }

    public static long doubleToLong(Double doubleValue)
    {
        int sign = doubleValue < 0 ? -1 : 1;  // 负数的 (doubleValue + eps).longValue() 会 + 1，所以统一使用正数
        doubleValue = doubleValue * sign + DOUBLE_EPS.getEps();

        if (doubleValue > Long.MAX_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("double 强转为 long 存不下！doubleValue=%s", doubleValue)
            ));
        }
        return doubleValue.longValue() * sign;
    }

    public static long floatToLong(Float floatValue)
    {
        int sign = floatValue < 0 ? -1 : 1;  // 负数的 (floatValue + eps).longValue() 会 + 1，所以统一使用正数
        floatValue = floatValue * sign + FLOAT_EPS.getFloatEps();

        if (floatValue > Long.MAX_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("float 强转为 long 存不下！floatValue=%s", floatValue)
            ));
        }
        return floatValue.longValue() * sign;
    }

    public static int doubleToInt(Double doubleValue)
    {
        int sign = doubleValue < 0 ? -1 : 1;  // 负数的 (doubleValue + eps).intValue() 会 + 1，所以统一使用正数
        doubleValue = doubleValue * sign + DOUBLE_EPS.getEps();

        if (doubleValue > Integer.MAX_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("double 强转为 int 存不下！doubleValue=%s", doubleValue)
            ));
        }
        return doubleValue.intValue() * sign;
    }

    public static int floatToInt(Float floatValue)
    {
        int sign = floatValue < 0 ? -1 : 1;  // 负数的 (floatValue + eps).intValue() 会 + 1，所以统一使用正数
        floatValue = floatValue * sign + FLOAT_EPS.getFloatEps();

        if (floatValue > Integer.MAX_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("float 强转为 int 存不下！floatValue=%s", floatValue)
            ));
        }
        return floatValue.intValue() * sign;
    }

    public static int longToInt(Long longValue)
    {
        if (longValue > Integer.MAX_VALUE || longValue < Integer.MIN_VALUE) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("long 强转为 int 存不下！longValue=%s", longValue)
            ));
        }
        return longValue.intValue();
    }


    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> double round(V num, int decimalPlaces)
    {
        if (num instanceof Double) {
            return roundByEffectivePlaces(num, 15, decimalPlaces);
        } else if (num instanceof Float) {
            return roundByEffectivePlaces(num, 6, decimalPlaces);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "不支持整数类型！仅支持 double, float! num.getClass()=%s", num.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> double roundByEffectivePlaces(V num, int effectivePlaces)
    {
        if (num instanceof Double) {
            return roundByEffectivePlaces(num, effectivePlaces, effectivePlaces);
        } else if (num instanceof Float) {
            return roundByEffectivePlaces(num, effectivePlaces, effectivePlaces);
        } else if (num instanceof Long || num instanceof Integer || num instanceof Short || num instanceof Byte) {
            return roundByEffectivePlaces(num, effectivePlaces, 0);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "Num must be an instance of double, float, long or int! num.getClass()=%s", num.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> double roundByEffectivePlaces(V num, int effectivePlaces, int decimalPlaces)
    {
        return (double) roundByEffectivePlacesExec(num, effectivePlaces, decimalPlaces, true);
    }

    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> BigDecimal roundReturnBigDecimal(V num, int decimalPlaces)
    {
        // Jdk8-17 的写法
        if (num instanceof Double) {
            return roundByEffectivePlacesReturnBigDecimal(num, 15, decimalPlaces);
        } else if (num instanceof Float) {
            return roundByEffectivePlacesReturnBigDecimal(num, 6, decimalPlaces);
        } else if (num instanceof BigDecimal) {
            return roundByEffectivePlacesReturnBigDecimal(num, -1, decimalPlaces);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "不支持整数类型！仅支持 double, float or BigDecimal! num.getClass()=%s", num.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }

        // // Jdk21+ 可使用以下代码
        // switch (num) {
        //     case Double d -> {
        //         return roundByEffectivePlacesReturnBigDecimal(num, 15, decimalPlaces);
        //     }
        //     case Float f -> {
        //         return roundByEffectivePlacesReturnBigDecimal(num, 6, decimalPlaces);
        //     }
        //     case BigDecimal decimal -> {
        //         return roundByEffectivePlacesReturnBigDecimal(num, -1, decimalPlaces);
        //     }
        //     default -> {
        //         Exception e = new IllegalArgumentException(String.format(
        //                 "不支持整数类型！仅支持 double, float or BigDecimal! num.getClass()=%s", num.getClass()
        //         ));
        //         exceptionLogAndThrow(e);
        //         throw new AfterExceptionLogException(e);
        //     }
        // }
    }

    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> BigDecimal roundByEffectivePlacesReturnBigDecimal(V num, int effectivePlaces)
    {
        if (num instanceof Double || num instanceof Float || num instanceof BigDecimal) {
            return roundByEffectivePlacesReturnBigDecimal(num, effectivePlaces, effectivePlaces);
        } else if (num instanceof Long || num instanceof Integer || num instanceof Short || num instanceof Byte) {
            return roundByEffectivePlacesReturnBigDecimal(num, effectivePlaces, 0);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "Num must be an instance of double, float, BigDecimal, long or int! num.getClass()=%s", num.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
    }

    /**
     * @see roundByEffectivePlacesExec
     */
    public static <V extends Number> BigDecimal roundByEffectivePlacesReturnBigDecimal(
            V num, int effectivePlaces, int decimalPlaces)
    {
        return (BigDecimal) roundByEffectivePlacesExec(num, effectivePlaces, decimalPlaces, false);
    }

    /**
     * @param effectivePlaces 有效位数，-1指不限制有效位数
     * @param decimalPlaces 保留几位小数
     */
    private static Object roundByEffectivePlacesExec(
            Object obj, int effectivePlaces, int decimalPlaces, boolean ifReturnDouble)
    {
        if (decimalPlaces < 0) {
            exceptionLogAndThrow(new IllegalArgumentException(String.format(
                    "decimalPlaces 不能小于0！decimalPlaces=%s", decimalPlaces)
            ));
        }
        if (obj instanceof Double && effectivePlaces > 15) {
            exceptionLogAndThrow(new IllegalArgumentException(String.format(
                    "因为 double 有效位数15-16位，所以最多只支持15位有效位数！effectivePlaces=%s", effectivePlaces)
            ));
        } else if (obj instanceof Float && effectivePlaces > 6) {
            exceptionLogAndThrow(new IllegalArgumentException(String.format(
                    "因为 float 有效位数只有6-7位，所以最多只支持6位有效位数！effectivePlaces=%s", effectivePlaces)
            ));
        } else if (effectivePlaces <= 0) {
            if (effectivePlaces != -1) {
                exceptionLogAndThrow(new IllegalArgumentException(String.format(
                        "effectivePlaces 不能小于等于0！effectivePlaces=%s", effectivePlaces)
                ));
            }
        }

        BigDecimal bigDecimalValue;
        if (obj instanceof BigDecimal) {
            bigDecimalValue = (BigDecimal) obj;
        } else if (obj instanceof Double || obj instanceof Float) {
            if (obj instanceof Float) {
                obj = ((Float) obj).doubleValue();
            }
            bigDecimalValue = new BigDecimal((Double) obj);
        } else if (obj instanceof Long) {
            bigDecimalValue = new BigDecimal((Long) obj);
        } else if (obj instanceof Integer) {
            bigDecimalValue = new BigDecimal((Integer) obj);
        } else {
            Exception e = new IllegalArgumentException(String.format(
                    "obj.getClass()=%s must be an instance of Number", obj.getClass()
            ));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
        int sign = bigDecimalValue.compareTo(BIG_DECIMAL_0) < 0 ? -1 : 1;  // 统一使用正数
        BigDecimal bigDecimalSign = new BigDecimal(sign);
        bigDecimalValue = bigDecimalValue.multiply(bigDecimalSign);

        BigDecimal bigIntegerPart = new BigDecimal(0);
        int decimalPlacesLeft = effectivePlaces;
        if (bigDecimalValue.compareTo(BIG_DECIMAL_1) >= 0)
        {
            BigDecimal bigIntegerPartSub = bigDecimalValue;
            int integerPartPlaces = 1;
            while ((bigIntegerPartSub = downDivide10(bigIntegerPartSub)).compareTo(BIG_DECIMAL_1) >= 0) {
                integerPartPlaces++;
            }
            decimalPlacesLeft -= integerPartPlaces;
            int remainderPlaces = decimalPlacesLeft < 0 ? -decimalPlacesLeft - 1 : 0;
            bigIntegerPart = bigDecimalValue.subtract(bigDecimalValue.remainder(pow(remainderPlaces)));

            if (decimalPlacesLeft < 0) {
                BigDecimal pow = pow(-decimalPlacesLeft);
                int round = downDivide(bigIntegerPart, downDivide10(pow))
                        .remainder(BIG_DECIMAL_10).intValue() >= 5 ? 1 : 0;
                bigIntegerPart = bigIntegerPart.subtract(bigIntegerPart.remainder(pow));
                if (round != 0) {
                    bigIntegerPart = bigIntegerPart.add(pow);
                }
            }
        }
        long decimalPart = 0;
        if (effectivePlaces == -1 || (decimalPlaces = Math.min(decimalPlaces, decimalPlacesLeft)) >= 0) {
            int fromPlaces = 0;
            if (bigDecimalValue.compareTo(BIG_DECIMAL_1) < 0) {
                BigDecimal decimalPartSub = bigDecimalValue;
                while ((decimalPartSub = decimalPartSub.multiply(BIG_DECIMAL_10)).compareTo(BIG_DECIMAL_1) < 0) {
                    fromPlaces++;
                }
            }
            decimalPlaces += fromPlaces;

            long decimalPartTimes10 = bigDecimalValue.subtract(bigIntegerPart)
                    .multiply(pow(decimalPlaces + 1)).longValue();
            decimalPart = decimalPartTimes10 / 10;
            if (decimalPartTimes10 % 10 >= 5) {
                decimalPart += 1;
            }
        }
        BigDecimal bigDecimalPart = new BigDecimal(0);
        if (decimalPart > 0) {
            bigDecimalPart = new BigDecimal(decimalPart).multiply(pow(-decimalPlaces));
        }
        BigDecimal result = bigIntegerPart.add(bigDecimalPart).multiply(bigDecimalSign);
        return ifReturnDouble ? result.doubleValue() : result;
    }

    public static BigDecimal pow(int pow)
    {
        int sign = pow < 0 ? -1 : 1;
        pow *= sign;
        BigDecimal bigDecimal = BIG_DECIMAL_10.pow(pow);
        if (sign == -1) {
            bigDecimal = new BigDecimal(1).divide(bigDecimal, pow, RoundingMode.HALF_UP);
        }
        return bigDecimal;
    }

    private static final BigDecimal BIG_DECIMAL_0 = new BigDecimal(0);
    private static final BigDecimal BIG_DECIMAL_1 = new BigDecimal(1);
    private static final BigDecimal BIG_DECIMAL_10 = new BigDecimal(10);

    public static BigDecimal downDivide10(BigDecimal a)
    {
        return downDivide(a, BIG_DECIMAL_10);
    }

    public static BigDecimal downDivide(BigDecimal a, BigDecimal b)
    {
        return a.divide(b, RoundingMode.DOWN);
    }

    /**
     * @param minExponent 为 null 时，无限制
     * @return <pre> If 10^n <= abs(a) < 10^(n+1), return n;
     * if 1 <= abs(a) < 10, return 0;
     * if 10 <= abs(a) < 100, return 1;
     * if 0.1 <= abs(a) < 1, return -1.</pre>
     */
    public static int getExponent(double a, @Nullable Integer minExponent)
    {
        if (minExponent != null && minExponent > 0) {
            exceptionLogAndThrow(new IllegalArgumentException(
                    String.format("MinExponent must be negative! minExponent=%s", minExponent)
            ));
        }
        int exponent = 0;
        if ((a = abs(a)) >= 1) {
            while ((a /= 10) >= 1) {
                exponent++;
            }
        } else {
            while ((minExponent == null || exponent > minExponent) && a < 1) {
                a *= 10;
                exponent--;
            }
        }
        return exponent;
    }

    // public static void main(String[] args)
    // {
    //     double eps = DOUBLE_EPS.getEps();
    //     requireTrue(roundByEffectivePlaces(-1.0005, 4) == -1);
    //     requireTrue(roundByEffectivePlaces(1.0005, 4) == 1);
    //     requireTrue(roundByEffectivePlaces(-1.0005 * (1 + eps), 4) == -1.001);
    //     requireTrue(roundByEffectivePlaces(1.0005 * (1 + eps), 4) == 1.001);
    //
    //     requireTrue(roundByEffectivePlaces(-1.5e-3 * (1 - eps), 1) == -1e-3);
    //     requireTrue(roundByEffectivePlaces(1.0005e-3 * (1 - eps), 4) == 1e-3);
    //     requireTrue(roundByEffectivePlaces(-1.5e-3, 1) == -2e-3);
    //     requireTrue(roundByEffectivePlaces(1.0005e-3, 4) == 1.001e-3);
    //
    //     long start = System.currentTimeMillis();
    //     double value = 1e24;
    //     while ((value /= 10) > 2e-6) {
    //         requireTrue(roundByEffectivePlaces(-1.5 * value * (1 - eps), 1) == -value);
    //         requireTrue(roundByEffectivePlaces(1.5 * value * (1 - eps), 1) == value);
    //         requireTrue(roundByEffectivePlaces(-1.5 * value * (1 + eps), 1) == -2 * value);
    //         requireTrue(roundByEffectivePlaces(1.5 * value * (1 + eps), 1) == 2 * value);
    //     }
    //     log.info("double take: {}ms", System.currentTimeMillis() - start);
    //
    //     start = System.currentTimeMillis();
    //     StringBuilder val = new StringBuilder("1");
    //     int scale = 60;  // 30/60耗时20ms/40ms，120耗时130ms
    //     while (scale > 0) {
    //         val.append("0");
    //         scale--;
    //     }
    //     BigDecimal bigOne = new BigDecimal(new BigInteger(val.toString()));
    //     while ((bigOne = bigOne.divide(BIG_DECIMAL_10, scale, RoundingMode.DOWN))
    //             .compareTo(new BigDecimal(new BigInteger("1"), 60)) >= 0)  // 60/240 耗时15ms/50ms，500 耗时250ms
    //     {
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("1.5")),
    //                 1).compareTo(bigOne.multiply(new BigDecimal("2"))) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("1.4999")),
    //                 1).compareTo(bigOne) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("-1.5")),
    //                 1).compareTo(bigOne.multiply(new BigDecimal("-2"))) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("-1.4999")),
    //                 1).compareTo(bigOne.multiply(new BigDecimal("-1"))) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("1.0005")),
    //                 4).compareTo(bigOne.multiply(new BigDecimal("1.001"))) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("1.0004999")),
    //                 4).compareTo(bigOne) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("-1.0005")),
    //                 4).compareTo(bigOne.multiply(new BigDecimal("-1.001"))) == 0);
    //         requireTrue(roundByEffectivePlacesReturnBigDecimal(bigOne.multiply(new BigDecimal("-1.0004999")),
    //                 4).compareTo(bigOne.multiply(new BigDecimal("-1"))) == 0);
    //         scale++;
    //     }
    //     log.info("BigDecimal {}times, take: {}ms", scale, System.currentTimeMillis() - start);
    //
    //     requireTrue(roundReturnBigDecimal(new BigDecimal("16837.0595"), 3)
    //             .compareTo(new BigDecimal("16837.06")) == 0);
    //     requireTrue(roundReturnBigDecimal(new BigDecimal("16837.059499"), 3)
    //             .compareTo(new BigDecimal("16837.059")) == 0);
    //     requireTrue(roundReturnBigDecimal(new BigDecimal("0.0005995"), 3)
    //             .compareTo(new BigDecimal("0.0006")) == 0);
    //     requireTrue(roundReturnBigDecimal(new BigDecimal("0.000599499"), 3)
    //             .compareTo(new BigDecimal("0.000599")) == 0);
    //
    //     requireTrue(roundByEffectivePlaces(100_500, 3) == 101_000);
    //     requireTrue(roundByEffectivePlaces(-100_500, 3) == -101_000);
    //     requireTrue(roundByEffectivePlaces(999_500, 3) == 1000_000);
    //     requireTrue(roundByEffectivePlaces(-999_500, 3) == -1000_000);
    //
    //     requireTrue(roundByEffectivePlaces(1.000_4999_9999_9999e18, 4) == 1e18);
    //     requireTrue(roundByEffectivePlaces(-1.000_4999_9999_9999e18, 4) == -1e18);
    //     requireTrue(roundByEffectivePlaces(9.999_4999_9999_9999e17, 4) == 9.999e17);
    //     requireTrue(roundByEffectivePlaces(-9.999_4999_9999_9999e17, 4) == -9.999e17);
    //
    //     requireTrue(roundByEffectivePlaces(1.000_4999_9999_9999e19, 4) == 1e19);
    //     requireTrue(roundByEffectivePlaces(-1.000_4999_9999_9999e19, 4) == -1e19);
    //     requireTrue(roundByEffectivePlaces(9.999_4999_9999_9999e19, 4) == 9.999e19);
    //     requireTrue(roundByEffectivePlaces(-9.999_4999_9999_9999e19, 4) == -9.999e19);
    // }

    // public static void main(String[] args)
    // {
    //     requireTrue(isEqual(10.0f, 10.0001));
    //     requireTrue(isNotEqual(10.0f, 10.000101));
    //     requireTrue(isEqual(99.0f, 99.0001));
    //     requireTrue(isNotEqual(99.0f, 99.000101));
    //
    //     requireTrue(isEqual(1, 1.00001));
    //     requireTrue(isNotEqual(1, 1.0000101));
    //     requireTrue(isEqual(9, 9.00001));
    //     requireTrue(isNotEqual(9, 9.0000101));
    //
    //     requireTrue(isEqual(0.1f, 0.1 + 9e-7));
    //     requireTrue(isNotEqual(0.1f, 0.10000101));
    //     requireTrue(isEqual(0.9f, 0.9 + 9e-7));
    //     requireTrue(isNotEqual(0.9f, 0.90000101));
    //
    //     requireTrue(isEqual(0.01f, 0.01 + 9e-7));
    //     requireTrue(isNotEqual(0.01f, 0.01000101));
    //     requireTrue(isEqual(0.09f, 0.09 + 9e-7));
    //     requireTrue(isNotEqual(00.9f, 0.09000101));
    //
    //     requireTrue(isEqual(0.0, 0.9e-6f));
    //     requireTrue(isNotEqual(0.0, 1.01e-6f));
    //     requireTrue(isEqual(0.0, -0.9e-6f));
    //     requireTrue(isNotEqual(0.0, -1.01e-6f));
    //     requireTrue(isEqual(5e-7, -4.9e-7f));
    //     requireTrue(isNotEqual(5e-7, -5.01e-7f));
    //     requireTrue(isNotEqual(5.01e-7, -5e-7f));
    // }
}

/**
 * 使用外部类而不是内部类的原因：让唯一的调用方本文件中 NumUtil 的方法只能调用 getFloatEps() 执行检查判断，而不是 eps.floatEps
 */
@Data
class EPS
{
    private final int effectivePlaces;
    private final double maybeSmallEps;
    private final double eps;
    private final float floatEps;

    EPS(int effectivePlaces)
    {
        this.effectivePlaces = effectivePlaces;
        maybeSmallEps = Math.pow(10, effectivePlaces);
        eps = maybeSmallEps * (1 + maybeSmallEps);
        floatEps = Double.valueOf(eps).floatValue();
    }

    float getFloatEps()
    {
        if (effectivePlaces < -7) {
            Exception e = new IllegalSysArgumentException(String.format(
                    "effectivePlaces=%s < -7, 请直接使用 double eps", effectivePlaces));
            exceptionLogAndThrow(e);
        }
        return floatEps;
    }
}
