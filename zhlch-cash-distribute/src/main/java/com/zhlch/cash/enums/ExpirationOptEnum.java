package com.zhlch.cash.enums;

import org.springframework.data.redis.core.V3_4.expire.ExpirationOptions;

/**
 * <pre> The optional arguments enum of Redis command EXPIRE
 * The purpose of this class is to let ExpirationOptions become singleton.</pre>
 * <pre> Redis 的 EXPIRE 命令选项枚举
 * 本类目的：让 ExpirationOptions 成为单例对象</pre>
 * @author zhlch
 * @date 2026/11/21
 */
public enum ExpirationOptEnum
{
    ALWAYS(ExpirationOptions.builder().build()),  // The default value of not using options. 不使用命令选项时的默认值
    NX(ExpirationOptions.builder().nx().build()),
    XX(ExpirationOptions.builder().xx().build()),
    // Comment from .gt(): Apply to fields when the new expiration is greater than the current one.
    GT(ExpirationOptions.builder().gt().build()),
    // Comment from .lt(): Apply to fields when the new expiration is lower than the current one.
    LT(ExpirationOptions.builder().lt().build());

    public final ExpirationOptions opt;

    ExpirationOptEnum(ExpirationOptions opt)
    {
        this.opt = opt;
    }
}
