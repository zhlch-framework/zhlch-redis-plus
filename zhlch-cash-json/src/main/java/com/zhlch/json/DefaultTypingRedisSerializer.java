package com.zhlch.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhlch.util.ListUtil;
import lombok.NonNull;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.util.Assert;

import java.io.IOException;

/**
 * @author zhlch
 * @date 2026/11/17
 */
public class DefaultTypingRedisSerializer<T> implements RedisSerializer<T>
{
    private final ObjectMapper mapper;

    public DefaultTypingRedisSerializer(@NonNull ObjectMapper mapper)
    {
        this.mapper = mapper;
    }

    @Override
    public byte[] serialize(T value) throws SerializationException
    {
        if (value == null) {
            return ListUtil.EMPTY_BYTES;
        }
        try {
            return mapper.writer().writeValueAsBytes(value);
        } catch (JsonProcessingException e) {
            throw new SerializationException(String.format("Could not write JSON: %s", e.getMessage()), e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T deserialize(byte[] source) throws SerializationException
    {
        return (T) deserialize(source, Object.class);
    }

    public <R> R deserialize(byte [] source, Class<R> type) throws SerializationException
    {
        Assert.notNull(type, "Deserialization type must not be null; "
                + "Please provide the param, Object.class, to make use of Jackson's default typing.");

        if (ListUtil.isEmpty(source)) {
            return null;
        }
        try {
            // It is necessary to use readValue(source, type/Object.class)
            // instead of readValue(source), or there would be an exception.
            return mapper.reader().readValue(source, type);
        } catch (IOException e) {
            throw new SerializationException(String.format("Could not read JSON: %s", e.getMessage()), e);
        }
    }
}
