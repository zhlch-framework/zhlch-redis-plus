package com.zhlch.log.exception.sys;

/** 系统 CAS 失败/代码错误异常类，非前端用户参数错误
 * @author zhlch
 * @date 2026/11/7
 */
public class CASSysException extends RuntimeException
{
    public static CASSysException getInstance()
    {
        return getInstance("");
    }

    public static CASSysException getInstance(String message)
    {
        return new CASSysException(getMsg(message));
    }

    private static String getMsg(String message)
    {
        return String.format("%s\t当前线程名: %s", message, Thread.currentThread().getName());
    }

    public CASSysException getInstance(Throwable cause)
    {
        return getInstance("", cause);
    }

    public CASSysException getInstance(String message, Throwable cause)
    {
        return new CASSysException(getMsg(message), cause);
    }

    private CASSysException(String message)
    {
        super(message);
    }

    private CASSysException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
