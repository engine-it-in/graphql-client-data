package ru.nikitinia.gqlclientdata.component.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;
import ru.nikitinia.gqlclientdata.component.properties.redis.RedisCustomProperties;
import ru.nikitinia.gqlclientdata.component.wrapper.RedisCacheWrapper;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataRepositories {

    public final Repository repository;
    public final RedisCacheWrapper redisCacheWrapper;
    public final RedisCustomProperties redisCustomProperties;

    public Mono<Void> putInCacheAsync(String vin, DataPackage dataPackage) {
        return Mono.fromRunnable(() ->
                        repository.save(redisCacheWrapper.getRedisCacheWithTimeToLive(vin, dataPackage))
                )
                .doOnSuccess(
                        doIt -> log.info("GraphQlClient -> put in cache. key: {}, dataPackage: {}", vin, dataPackage)
                )
                .doOnError(
                        throwable -> log.error("GraphQlClient -> put in cache. RedisException: {}", throwable.getMessage())
                )
                .retryWhen(
                        Retry.backoff(
                                redisCustomProperties.retryMaxAttempts(),
                                Duration.ofMillis(redisCustomProperties.intervalRetry())
                        )
                )
                .onErrorResume(throwable -> Mono.empty())
                .then()
                .subscribeOn(Schedulers.boundedElastic());
    }

    public RedisCache findInCache(String vin) {
        try {
            return repository.findById(vin).orElse(null);
        } catch (Exception exception) {
            log.error("GraphQl -> find in cache. RedisException: {}", exception.getMessage());
        }
        return null;
    }

}
