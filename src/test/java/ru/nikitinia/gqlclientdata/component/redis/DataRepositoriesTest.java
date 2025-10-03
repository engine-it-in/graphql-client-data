package ru.nikitinia.gqlclientdata.component.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.nikitinia.gqlclientdata.component.properties.redis.RedisCustomProperties;
import ru.nikitinia.gqlclientdata.component.wrapper.RedisCacheWrapper;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_LONG;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {DataRepositories.class})
class DataRepositoriesTest {

    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    @MockitoBean
    public Repository repository;
    @MockitoBean
    public RedisCacheWrapper redisCacheWrapper;
    @MockitoBean
    public RedisCustomProperties redisCustomProperties;

    @Autowired
    private DataRepositories dataRepositories;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void checkVinDataRepositories() {
        assertThat(dataRepositories)
                .hasFieldOrPropertyWithValue("vinRepository", repository)
                .hasFieldOrPropertyWithValue("redisCacheWrapper", redisCacheWrapper)
                .hasFieldOrPropertyWithValue("redisCustomProperties", redisCustomProperties)
        ;
    }

    @Test
    void putInCacheAsync_shouldReturnResult() {
        final String vin = TEST_STRING;
        final DataPackage dataPackage = TestData.getDataPackage();
        final Long timeToLive = TEST_LONG;

        final RedisCache redisCache =
                RedisCache.builder()
                        .id(vin)
                        .dataPackage(dataPackage)
                        .timeToLive(timeToLive)
                        .build();

        when(redisCacheWrapper.getRedisCacheWithTimeToLive(vin, dataPackage))
                .thenReturn(redisCache);

        when(repository.save(redisCache))
                .thenReturn(redisCache);

        when(redisCustomProperties.retryMaxAttempts())
                .thenReturn(3L);

        when(redisCustomProperties.intervalRetry())
                .thenReturn(10L);

        assertThat(dataRepositories.putInCacheAsync(vin, dataPackage).block())
                .isNull();

        assertThat(outputStream.toString().trim())
                .contains("GraphQlClient -> put in cache. key:")
                .contains(vin)
                .contains("dataPackage: ")
                .contains(dataPackage.toString())
        ;

        verify(redisCacheWrapper).getRedisCacheWithTimeToLive(vin, dataPackage);
        verify(repository).save(redisCache);
        verify(redisCustomProperties).intervalRetry();
        verify(redisCustomProperties).retryMaxAttempts();
    }

    @Test
    void putInCacheAsync_shouldThrownException() {
        final String vin = TEST_STRING;
        final DataPackage dataPackage = TestData.getDataPackage();
        final Long timeToLive = TEST_LONG;

        final RedisCache redisCache =
                RedisCache.builder()
                        .id(vin)
                        .dataPackage(dataPackage)
                        .timeToLive(timeToLive)
                        .build();

        final RuntimeException exception = new RuntimeException(TEST_STRING);

        when(redisCacheWrapper.getRedisCacheWithTimeToLive(vin, dataPackage))
                .thenReturn(redisCache);

        when(repository.save(redisCache))
                .thenThrow(exception);

        when(redisCustomProperties.retryMaxAttempts())
                .thenReturn(3L);

        when(redisCustomProperties.intervalRetry())
                .thenReturn(10L);

        assertThat(dataRepositories.putInCacheAsync(vin, dataPackage).block())
                .isNull();

        assertThat(outputStream.toString().trim())
                .contains("GraphQlClient -> -> put in cache. RedisException:")
                .contains(exception.getMessage())
        ;

        verify(redisCacheWrapper, times(4)).getRedisCacheWithTimeToLive(vin, dataPackage);
        verify(repository, times(4)).save(redisCache);
        verify(redisCustomProperties).intervalRetry();
        verify(redisCustomProperties).retryMaxAttempts();
    }

    @Test
    void findInCache_shouldFind() {
        final RedisCache redisCache = TestData.getTestRedisCache();

        when(repository.findById(redisCache.id()))
                .thenReturn(Optional.of(redisCache));

        assertThat(dataRepositories.findInCache(redisCache.id()))
                .usingRecursiveComparison()
                .isEqualTo(redisCache);

        verify(repository).findById(redisCache.id());

    }

    @Test
    void findInCache_shouldNotFind() {
        final RedisCache redisCache = TestData.getTestRedisCache();

        when(repository.findById(redisCache.id()))
                .thenReturn(Optional.empty());

        assertThat(dataRepositories.findInCache(redisCache.id()))
                .isNull();

        verify(repository).findById(redisCache.id());
    }

    @Test
    void findInCache_shouldThrownException() {
        final RedisCache redisCache = TestData.getTestRedisCache();
        final RuntimeException exception = new RuntimeException(TEST_STRING);

        when(repository.findById(redisCache.id()))
                .thenThrow(exception);

        assertThat(dataRepositories.findInCache(redisCache.id()))
                .isNull();

        assertThat(outputStream.toString().trim())
                .contains("GraphQlClient -> find in cache. RedisException:")
                .contains(exception.getMessage())
        ;

        verify(repository).findById(redisCache.id());
    }

}