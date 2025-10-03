package ru.nikitinia.gqlclientdata.component.redis;

import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import ru.alfastrah.odm.authpartnerstarter.provider.client.AuthFeignService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducerConfig;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestPropertySource(properties = {
        "partner-attributes.cacheTokenTimeToLiveSeconds=1",
        "partner-attributes.systemDataList[0].string=string",
        "partner-attributes.systemDataList[0].string=string",
        "partner-attributes.systemDataList[0].uri=string",
        "clients.data.service.url=string",
        "clients.data.settings.systemName=string",
        "clients.data.settings.connectCreateTimeoutMillis=1000",
        "clients.data.settings.responseGetTimeMillis=1",
})
class RepositoryTest {

    @Container
    private static final RedisContainer REDIS_CONTAINER =
            new RedisContainer(DockerImageName.parse("redis:7.2-alpine")
            );

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private AuthFeignService authFeignService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private Repository repository;


    @DynamicPropertySource
    private static void registerRedisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", REDIS_CONTAINER::getHost);
        registry.add("spring.data.redis.port", () -> REDIS_CONTAINER.getMappedPort(6379).toString());
    }

    @BeforeEach
    void cleanBase() {
        repository.deleteAll();
    }

    @Test
    void checkContainerRun() {
        assertTrue(REDIS_CONTAINER.isRunning());
    }

    @Test
    void save_shouldDo() {
        final RedisCache redisCache = TestData.getTestRedisCache();

        assertThat(repository.save(redisCache))
                .usingRecursiveComparison()
                .isEqualTo(redisCache);
    }

    @Test
    void save_shouldThrown() {
        assertThatThrownBy(() -> repository.save(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Entity must not be null");
    }

    @Test
    void findById_shouldFind() {
        final RedisCache redisCache = TestData.getTestRedisCache();

        repository.save(redisCache);

        assertThat(repository.findById(redisCache.id()))
                .usingRecursiveComparison()
                .isEqualTo(Optional.of(redisCache))
        ;
    }

    @Test
    void findById_shouldNotFindWrongId() {
        final RedisCache redisCache = TestData.getTestRedisCache();

        repository.save(redisCache);

        assertThat(repository.findById("some not exist data"))
                .isEmpty();
    }

    @Test
    void findById_shouldNotFindBecauseTimeToLiveIsOver() throws InterruptedException {
        final RedisCache redisCache = TestData.getTestRedisCache();

        repository.save(redisCache);

        long timeToLiveOverEnd =
                (redisCache.timeToLive() * 1000) + redisCache.timeToLive();

        Thread.sleep(timeToLiveOverEnd);

        assertThat(repository.findById(redisCache.id()))
                .isEmpty();
    }


}