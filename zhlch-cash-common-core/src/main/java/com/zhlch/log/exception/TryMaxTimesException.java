package com.zhlch.log.exception;

/**
 * @author zhlch
 * @date 2026/11/6
 */
public class TryMaxTimesException extends RuntimeException
{
    public static TryMaxTimesException getInstance(int tryTimes)
    {
        return getInstance(getMsg(tryTimes));
    }

    public static TryMaxTimesException getInstance(String message)
    {
        return new TryMaxTimesException(getMsg(message));
    }

    private static String getMsg(int tryTimes)
    {
        return String.format("已尝试%s次！", tryTimes);
    }

    private static String getMsg(String message)
    {
        return String.format("%s\t当前线程名: %s", message, Thread.currentThread().getName());
    }

    public TryMaxTimesException getInstance(int tryTimes, Throwable cause)
    {
        return getInstance(getMsg(tryTimes), cause);
    }

    public TryMaxTimesException getInstance(String message, Throwable cause)
    {
        return new TryMaxTimesException(getMsg(message), cause);
    }

    private TryMaxTimesException(String message)
    {
        super(message);
    }

    private TryMaxTimesException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
