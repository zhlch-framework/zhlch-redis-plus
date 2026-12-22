package com.zhlch.log.exception.sys;

/** 反射代码错误异常类，非前端用户参数错误
 * @author zhlch
 * @date 2026/12/9
 */
public class ReflectException extends RuntimeException
{
    public ReflectException()
    {
        super();
    }

    public ReflectException(String message)
    {
        super(message);
    }

    public ReflectException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public ReflectException(Throwable cause)
    {
        super(cause);
    }
}
