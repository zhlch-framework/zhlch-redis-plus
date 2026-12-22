package com.zhlch.util;

import java.util.List;

/**
 * @author zhlch
 * @date 2026/11/17
 */
public class ListUtil
{
    public static final byte[] EMPTY_BYTES = new byte[0];

    public static boolean isEmpty(List<?> list)
    {
        return list == null || list.isEmpty();
    }

    public static boolean isNotEmpty(List<?> list)
    {
        return !isEmpty(list);
    }

    public static <T> boolean isEmpty(T[] arr)
    {
        return arr == null || arr.length == 0;
    }

    public static <T> boolean isNotEmpty(T[] arr)
    {
        return !isEmpty(arr);
    }

    public static boolean isEmpty(byte[] arr)
    {
        return arr == null || arr.length == 0;
    }

    public static boolean isNotEmpty(byte[] arr)
    {
        return !isEmpty(arr);
    }

    public static boolean isEmpty(int[] arr)
    {
        return arr == null || arr.length == 0;
    }

    public static boolean isNotEmpty(int[] arr)
    {
        return !isEmpty(arr);
    }

    public static <T> T getFirst(List<T> list)
    {
        // return list.getFirst();  // Jdk8-17 list.get(0);
        return list.get(0);  // Jdk21+ list.get(0);
    }

    public static <T> void addFirst(List<T> list, T item)
    {
        // list.addFirst(item);  // Jdk8-17 list.add(0, item);
        list.add(0, item);  // Jdk21+ list.add(0, item);
    }
}
