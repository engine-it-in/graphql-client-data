package ru.nikitinia.gqlclientdata.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.clients.graphql.service.GraphQlClientService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducer;
import ru.nikitinia.gqlclientdata.component.redis.DataRepositories;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.model.request.Request;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {GraphQlService.class})
class GraphQlServiceTest {

    private final ByteArrayOutputStream outputStream =
            new ByteArrayOutputStream();

    @Autowired
    private GraphQlService graphQlService;

    @MockitoBean
    private GraphQlClientService graphQlClientService;

    @MockitoBean
    private DataRepositories dataRepositories;

    @MockitoBean
    private KafkaProducer kafkaProducer;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void checkService() {
        assertThat(graphQlService)
                .hasFieldOrPropertyWithValue("graphQlClientService", graphQlClientService)
                .hasFieldOrPropertyWithValue("vinDataRepositories", dataRepositories)
                .hasFieldOrPropertyWithValue("kafkaProducer", kafkaProducer)
        ;
    }

    @Test
    void processingData_shouldDoFull() {
        final RedisCache redisCache = TestData.getTestRedisCache();
        final Request request = Request.builder().vin(redisCache.id()).build();

        when(dataRepositories.findInCache(request.vin()))
                .thenReturn(null);

        when(graphQlClientService.dataCarHistoryByVin(redisCache.id()))
                .thenReturn(Mono.just(redisCache.dataPackage()));

        when(dataRepositories.putInCacheAsync(redisCache.id(), redisCache.dataPackage()))
                .thenReturn(Mono.empty());

        when(kafkaProducer.sendDataAsync(redisCache.id(), redisCache.dataPackage()))
                .thenReturn(Mono.empty());

        assertThat(graphQlService.processingData(request))
                .usingRecursiveComparison()
                .isEqualTo(redisCache.dataPackage());

        assertThat(outputStream.toString().trim())
                .contains("Find RedisCache in cache:")
                .contains("null")
                .contains("dataPackage from paramData: ")
                .contains(redisCache.dataPackage().toString())
        ;

        verify(dataRepositories).findInCache(request.vin());
        verify(graphQlClientService).dataCarHistoryByVin(redisCache.id());
        verify(dataRepositories).putInCacheAsync(redisCache.id(), redisCache.dataPackage());
        verify(kafkaProducer).sendDataAsync(redisCache.id(), redisCache.dataPackage());
    }

    @Test
    void processingData_shouldGetFromRedis() {
        final RedisCache redisCache = TestData.getTestRedisCache();
        final Request request = Request.builder().vin(redisCache.id()).build();

        when(dataRepositories.findInCache(request.vin()))
                .thenReturn(redisCache);

        assertThat(graphQlService.processingData(request))
                .usingRecursiveComparison()
                .isEqualTo(redisCache.dataPackage());

        assertThat(outputStream.toString().trim())
                .contains("Find RedisCache in cache:")
                .contains(redisCache.toString())
        ;

        verify(dataRepositories).findInCache(request.vin());

    }

}