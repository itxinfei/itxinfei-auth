package net.oschina.j2cache.cache.support.util;

import java.io.IOException;

import net.oschina.j2cache.util.SerializationUtils;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;


public class J2CacheSerializer implements RedisSerializer<Object> {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(J2CacheSerializer.class);

    @Override
    public byte[] serialize(Object t) throws SerializationException {
        try {
            return SerializationUtils.serialize(t);
        } catch (IOException e) {
            log.error("j2cache序列化失败", e);
        }
        return null;
    }

    @Override
    public Object deserialize(byte[] bytes) throws SerializationException {
        try {
            return SerializationUtils.deserialize(bytes);
        } catch (IOException e) {
            log.error("j2cache反序列化失败", e);
        }
        return null;
    }

}
