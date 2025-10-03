package ru.nikitinia.gqlclientdata.component.wrapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.nikitinia.gqlclientdata.component.properties.redis.RedisCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_LONG;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {RedisCacheWrapper.class})
class RedisCacheWrapperTest {

    @Autowired
    private RedisCacheWrapper redisCacheWrapper;

    @MockitoBean
    private RedisCustomProperties redisCustomProperties;

    @Test
    void checkRedisCacheWrapper() {
        assertThat(redisCacheWrapper)
                .hasFieldOrPropertyWithValue("redisCustomProperties", redisCustomProperties)
        ;
    }

    @Test
    void getRedisCacheWithTimeToLive_shouldGetTimeToLiveInSecondsMonth() {
        final String vin = TEST_STRING;
        final DataPackage dataPackageFull = TestData.getDataPackage();
        final Long timeToLive = TEST_LONG;

        when(redisCustomProperties.timeToLiveInSecondsMonth())
                .thenReturn(timeToLive);

        assertThat(redisCacheWrapper.getRedisCacheWithTimeToLive(vin, dataPackageFull))
                .usingRecursiveComparison()
                .isEqualTo(
                        RedisCache.builder()
                                .id(vin)
                                .dataPackage(dataPackageFull)
                                .timeToLive(timeToLive)
                );

        verify(redisCustomProperties).timeToLiveInSecondsMonth();
    }

    @Test
    void getRedisCacheWithTimeToLive_shouldGetTimeToLiveInSecondsFifthMinute() {
        final String vin = TEST_STRING;
        final DataPackage dataPackageEmpty = DataPackage.builder().build();
        final Long timeToLive = TEST_LONG;

        when(redisCustomProperties.timeToLiveInSecondsFifthMinute())
                .thenReturn(timeToLive);

        assertThat(redisCacheWrapper.getRedisCacheWithTimeToLive(vin, dataPackageEmpty))
                .usingRecursiveComparison()
                .isEqualTo(
                        RedisCache.builder()
                                .id(vin)
                                .dataPackage(dataPackageEmpty)
                                .timeToLive(timeToLive)
                );

        verify(redisCustomProperties).timeToLiveInSecondsFifthMinute();
    }

}