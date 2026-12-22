package com.zhlch.util;

import lombok.extern.slf4j.Slf4j;

import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;

/**
 * @author zhlch
 * @date 2026/11/7
 */
@Slf4j
public class ThreadUtil
{
    public static void sleep(long millis)
    {
        sleep(millis, true);
    }

    public static void sleep(long millis, boolean isWarn)
    {
        if (millis > 0) {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                exceptionLogAndThrow(e);
            }
        } else {
            if (isWarn) {
                log.warn("sleep(long millis) 中的 millis 不能小于等于 0");
            }
        }
    }

    public static boolean sleepAndReturn(long millis)
    {
        return sleepAndReturn(millis, true);
    }

    public static boolean sleepAndReturn(long millis, boolean isWarn)
    {
        if (millis > 0) {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                log.warn("", e);
                return true;
            }
        } else {
            if (isWarn) {
                log.warn("sleepReturnIsInterrupted(long millis) 中的 millis 不能小于等于 0");
            }
        }
        return false;
    }
}
