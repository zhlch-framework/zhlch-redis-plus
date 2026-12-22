package com.zhlch.test;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author zhlch
 * @date 2026/11/3
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class TestPerson
{
    private Long id;

    private String name;

    public TestPerson(Long id, String name)
    {
        this.id = id;
        this.name = name;
    }
}
