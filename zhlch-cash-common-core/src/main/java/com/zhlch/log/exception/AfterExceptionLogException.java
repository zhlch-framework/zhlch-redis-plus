package com.zhlch.log.exception;

/** 仅用于已经在 catch 中打印过异常日志后的 throw
 * @author zhlch
 * @date 2026/11/6
 */
public class AfterExceptionLogException extends RuntimeException
{
    public AfterExceptionLogException(Throwable cause, String message)
    {
        super(message, cause);
    }

    public AfterExceptionLogException(Throwable cause)
    {
        super(cause);
    }
}
