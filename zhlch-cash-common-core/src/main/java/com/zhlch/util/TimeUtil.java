package com.zhlch.util;

import com.zhlch.log.exception.AfterExceptionLogException;
import com.zhlch.log.exception.TryMaxTimesException;
import com.zhlch.log.exception.sys.CASSysException;
import com.zhlch.util.constant.CommonConstant;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static com.zhlch.util.ObjUtil.exceptionLogAndThrow;

/**
 * @author zhlch
 * @date 2026/11/8
 */
@Slf4j
public class TimeUtil
{
    public static LocalDateTime now()
    {
        return fromTimestamp(getTimestamp());
    }

    public static LocalDateTime fromTimestamp(long timestamp)
    {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    @Deprecated  // 请使用 LocalDateTime dateTime = TimeUtil.now();
    public static Date newDate()
    {
        return newDate(getTimestamp());
    }

    @Deprecated   // 请使用 LocalDateTime dateTime = TimeUtil.fromTimestamp(timestamp);
    public static Date newDate(long timestamp)
    {
        return new Date(timestamp);
    }


    private static final AtomicLong TIMESTAMP_ATOM = new AtomicLong();

    public static long getTimestamp()
    {
        long timestamp, tryTimes = 0;
        boolean isSet = false;

        while ((timestamp = TIMESTAMP_ATOM.get()) == 0 && ++tryTimes <= CommonConstant.MAX_TIMES)
        {
            String msg = "尝试次数：{}";
            Object[] args = new Object[]{tryTimes};

            if (tryTimes == 1) {
                log.debug(msg, args);
            } else {
                log.info(msg, args);
            }
            isSet = setTimestamp();
            // 在 setTimestamp() 中创建线程最多耗时 4ms，所以这里休眠 2ms就够了
            ThreadUtil.sleep(2);
        }

        if (timestamp <= 0) {
            Exception e = TryMaxTimesException.getInstance(
                    String.format("timestamp=%s, isSet=%s", timestamp, isSet));
            exceptionLogAndThrow(e);
            throw new AfterExceptionLogException(e);
        }
        return timestamp;
    }

    private static boolean setTimestamp()
    {
        boolean isSet = TIMESTAMP_ATOM.compareAndSet(0, -1);
        if (isSet) {
            AtomicInteger isResetAtom = new AtomicInteger();
            try {
                long start = System.currentTimeMillis();
                new Thread(() -> {
                    try {
                        long takeTime = System.currentTimeMillis() - start, times = 0;
                        String msg = "创建线程耗时：{}ms";
                        Object[] args = new Object[]{takeTime};

                        if (takeTime <= 2 && takeTime >= 0) {
                            log.debug(msg, args);
                        } else {
                            log.warn(msg, args);
                        }

                        while (isResetAtom.get() == 0) {
                            long currentMs = System.currentTimeMillis();
                            TIMESTAMP_ATOM.set(currentMs);

                            if (times == 0) {
                                long takeTime2 = System.currentTimeMillis() - start;
                                String msg2 = "直到第一次获取到时间，耗时：{}ms";
                                Object[] args2 = new Object[]{takeTime2};

                                if (takeTime2 <= 2 && takeTime2 >= 0) {
                                    log.debug(msg2, args2);
                                } else {
                                    log.warn(msg2, args2);
                                }
                                times++;
                            }
                            ThreadUtil.sleep(1);
                        }
                    } catch (Throwable t) {
                        log.error("", CASSysException.getInstance());

                        if (isResetAtom.compareAndSet(0, 1)) {
                            TIMESTAMP_ATOM.set(0);
                        }
                    }
                }).start();
            } catch (Throwable t) {
                log.error("", CASSysException.getInstance());

                if (isResetAtom.compareAndSet(0, 1)) {
                    TIMESTAMP_ATOM.set(0);
                }
            }
        }
        return isSet;
    }
}
