package ru.nikitinia.gqlclientdata.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.clients.graphql.service.GraphQlClientService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducer;
import ru.nikitinia.gqlclientdata.component.redis.DataRepositories;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.model.request.Request;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class GraphQlService {

    private final GraphQlClientService graphQlClientService;
    private final DataRepositories dataRepositories;
    private final KafkaProducer kafkaProducer;

    public DataPackage processingData(Request request) {

        RedisCache redisCache
                = dataRepositories.findInCache(request.vin());
        log.info("Find RedisCache in cache: {}", redisCache);

        if (redisCache != null) {

            return Optional.of(redisCache)
                    .map(RedisCache::dataPackage)
                    .orElseGet(() -> DataPackage.builder().build());
        } else {
            return graphQlClientService.dataCarHistoryByVin(request.vin())
                    .flatMap(dataPackage ->
                            Mono.zip(
                                    dataRepositories.putInCacheAsync(request.vin(), dataPackage),
                                    kafkaProducer.sendDataAsync(request.vin(), dataPackage)
                            ).thenReturn(dataPackage)
                    )
                    .doOnNext(
                            dataPackage -> log.info("dataPackage from paramData: {}", dataPackage))
                    .block();
        }
    }
}