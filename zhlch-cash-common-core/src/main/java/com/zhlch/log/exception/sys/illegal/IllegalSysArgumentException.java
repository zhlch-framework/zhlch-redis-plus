package com.zhlch.log.exception.sys.illegal;

/** 系统参数错误/代码错误异常类，非前端用户参数错误
 * @author zhlch
 * @date 2026/11/4
 */
public class IllegalSysArgumentException extends RuntimeException
{
    public IllegalSysArgumentException()
    {
        super();
    }

    public IllegalSysArgumentException(String s)
    {
        super(s);
    }

    public IllegalSysArgumentException(String message, Throwable cause)
    {
        super(message, cause);
    }

    public IllegalSysArgumentException(Throwable cause)
    {
        super(cause);
    }
}
