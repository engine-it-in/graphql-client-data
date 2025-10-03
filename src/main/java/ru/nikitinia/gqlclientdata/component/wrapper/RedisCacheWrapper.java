package ru.nikitinia.gqlclientdata.component.wrapper;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import ru.nikitinia.gqlclientdata.component.properties.redis.RedisCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.ParamData;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;

import java.util.Collections;
import java.util.Optional;


@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(value = RedisCustomProperties.class)
public class RedisCacheWrapper {

    private final RedisCustomProperties redisCustomProperties;

    public RedisCache getRedisCacheWithTimeToLive(String vin, DataPackage dataPackage) {
        return RedisCache.builder()
                .id(vin)
                .dataPackage(dataPackage)
                .timeToLive(getTimeToLiveToRedisCache(dataPackage))
                .build();
    }

    private Long getTimeToLiveToRedisCache(DataPackage dataPackage) {
        return Optional.ofNullable(dataPackage)
                .map(DataPackage::paramData)
                .map(ParamData::value)
                .orElseGet(Collections::emptyList)
                .stream()
                .anyMatch(
                        value -> value.onAuction().equals(true)
                )
                ? redisCustomProperties.timeToLiveInSecondsMonth()
                : redisCustomProperties.timeToLiveInSecondsFifthMinute();
    }

}
