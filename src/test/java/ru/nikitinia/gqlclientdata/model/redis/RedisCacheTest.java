package ru.nikitinia.gqlclientdata.model.redis;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.nikitinia.gqlclientdata.util.Constant.RedisData.DATA_REDIS;

class RedisCacheTest {

    @Test
    void checkRedisHash() {

        Class<RedisCache> redisCacheClass = RedisCache.class;

        RedisHash redisHash = redisCacheClass.getAnnotation(RedisHash.class);

        assertThat(redisHash.value())
                .isEqualTo(DATA_REDIS);

    }

    @Test
    void checkTimeToLive() throws NoSuchFieldException {

        Field timeToLiveField = RedisCache.class.getDeclaredField("timeToLive");

        assertThat(timeToLiveField.isAnnotationPresent(TimeToLive.class))
                .isTrue();

    }

}