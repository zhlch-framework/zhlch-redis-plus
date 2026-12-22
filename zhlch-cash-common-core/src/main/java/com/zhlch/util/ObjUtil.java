package com.zhlch.util;

import com.zhlch.log.exception.AfterExceptionLogException;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * @author zhlch
 * @date 2026/11/6
 */
@Slf4j
public class ObjUtil
{
    public static void exceptionLogAndThrow(Exception e)
    {
        log.error("", e);  // Print from logger prints instead of system.out.
        throw new AfterExceptionLogException(e);
    }

    public static <T> T requireNotNull(T obj)
    {
        return requireNotNullPointer(obj, () -> null);
    }

    public static <T> T requireNotNullPointer(T obj, Supplier<String> errorMsgSupplier)
    {
        return requireNotNull(obj, () -> new NullPointerException(errorMsgSupplier.get()));
    }

    public static <T> T requireNotNull(T obj, Supplier<Exception> exceptionSupplier)
    {
        if (obj == null) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
        return obj;
    }

    public static void requireNull(Object obj)
    {
        requireNullLegalArgument(obj, () -> null);
    }

    public static void requireNullLegalArgument(Object obj, Supplier<String> errorMsgSupplier)
    {
        requireNull(obj, () -> new IllegalArgumentException(errorMsgSupplier.get()));
    }

    public static void requireNull(Object obj, Supplier<Exception> exceptionSupplier)
    {
        if (obj != null) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
    }


    public static void requireTrue(boolean bool)
    {
        requireTrueLegalArgument(bool, () -> null);
    }

    public static void requireTrueLegalArgument(boolean bool, Supplier<String> errorMsgSupplier)
    {
        requireTrue(bool, () -> new IllegalArgumentException(errorMsgSupplier.get()));
    }

    public static void requireTrue(boolean bool, Supplier<Exception> exceptionSupplier)
    {
        if (!bool) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
    }

    public static void requireFalse(boolean bool)
    {
        requireFalseLegalArgument(bool, () -> null);
    }

    public static void requireFalseLegalArgument(boolean bool, Supplier<String> errorMsgSupplier)
    {
        requireFalse(bool, () -> new IllegalArgumentException(errorMsgSupplier.get()));
    }

    public static void requireFalse(boolean bool, Supplier<Exception> exceptionSupplier)
    {
        if (bool) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
    }

    /**
     * require bool != null && bool
     */
    public static void requireTrue(Boolean bool)
    {
        requireTrueLegalArgument(bool, () -> null);
    }

    /**
     * @see requireTrue(Boolean)
     */
    public static void requireTrueLegalArgument(Boolean bool, Supplier<String> errorMsgSupplier)
    {
        requireTrue(bool, () -> new IllegalArgumentException(errorMsgSupplier.get()));
    }

    /**
     * @see requireTrue(Boolean)
     */
    public static void requireTrue(Boolean bool, Supplier<Exception> exceptionSupplier)
    {
        if (bool == null || !bool) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
    }

    /**
     * require bool == null || !bool
     */
    public static void requireFalse(Boolean bool)
    {
        requireFalseLegalArgument(bool, () -> null);
    }

    /**
     * @see requireFalse(Boolean)
     */
    public static void requireFalseLegalArgument(Boolean bool, Supplier<String> errorMsgSupplier)
    {
        requireFalse(bool, () -> new IllegalArgumentException(errorMsgSupplier.get()));
    }

    /**
     * @see requireFalse(Boolean)
     */
    public static void requireFalse(Boolean bool, Supplier<Exception> exceptionSupplier)
    {
        if (bool != null && bool) {
            exceptionLogAndThrow(exceptionSupplier.get());
        }
    }
}
