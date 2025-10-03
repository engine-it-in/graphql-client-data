package ru.nikitinia.gqlclientdata.component.properties.redis;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Builder
@ConfigurationProperties(value = "cache")
public record RedisCustomProperties(
        Long timeToLiveInSecondsFifthMinute,
        Long timeToLiveInSecondsMonth,
        Long retryMaxAttempts,
        Long intervalRetry
) {
}
