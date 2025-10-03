package ru.nikitinia.gqlclientdata.util;

import feign.RequestTemplate;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.clients.ConnectionData;
import ru.nikitinia.gqlclientdata.component.properties.clients.Service;
import ru.nikitinia.gqlclientdata.component.properties.clients.Settings;
import ru.nikitinia.gqlclientdata.component.properties.kafka.KafkaCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.redis.RedisCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.ParamData;
import ru.nikitinia.gqlclientdata.model.gql.Value;
import ru.nikitinia.gqlclientdata.model.gql.Data;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;
import ru.nikitinia.gqlclientdata.model.request.Request;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.*;

public class TestData {

    public static Service getTestService() {
        return Service.builder()
                .url(TEST_STRING)
                .build();
    }

    public static Settings getTestSettings() {
        return Settings.builder()
                .connectCreateTimeoutMillis(TEST_INT)
                .responseGetTimeMillis(TEST_LONG)
                .readTimeMillis(TEST_LONG)
                .writeTimeMillis(TEST_LONG)
                .followRedirect(true)
                .systemName(TEST_STRING)
                .wiretap(true)
                .build();
    }

    public static ConnectionData getTestConnectionData() {
        return ConnectionData.builder()
                .accessId(TEST_STRING)
                .build();
    }

    public static Data getTestCarHistoryData() {
        return Data.builder()
                .getDataPackage(getDataPackage())
                .build();
    }

    public static DataPackage getDataPackage() {
        return DataPackage.builder()
                .paramData(getTestParamData())
                .build();
    }

    public static ParamData getTestParamData() {
        return ParamData.builder()
                .value(List.of(getTestValue()))
                .success(true)
                .status(TEST_STRING)
                .checkDateTime(TEST_OFFSET_DATE_TIME)
                .createdDateTime(TEST_OFFSET_DATE_TIME)
                .build();
    }

    public static Value getTestValue() {
        return Value.builder()
                .onAuction(true)
                .productName(TEST_STRING)
                .auctionEndDate(TEST_OFFSET_DATE_TIME)
                .brand(TEST_STRING)
                .model(TEST_STRING)
                .vehicleType(TEST_STRING)
                .build();
    }

    public static ClientCustomProperties getTestCustomProperties() {
        return ClientCustomProperties.builder()
                .service(getTestService())
                .connectionData(getTestConnectionData())
                .settings(getTestSettings())
                .build();
    }

    public static KafkaCustomProperties getTestKafkaCustomProperties() {
        return KafkaCustomProperties.builder()
                .topic(TEST_STRING)
                .requestTimeoutMs(TEST_INT)
                .build();
    }

    public static RedisCustomProperties getTestRedisCustomProperties() {
        return RedisCustomProperties.builder()
                .timeToLiveInSecondsFifthMinute(TEST_LONG)
                .timeToLiveInSecondsMonth(TEST_LONG)
                .retryMaxAttempts(TEST_RETRY)
                .intervalRetry(TEST_INTERVAL_RETRY)
                .build();
    }

    public static RedisCache getTestRedisCache() {
        return RedisCache.builder()
                .id(TEST_STRING)
                .dataPackage(getDataPackage())
                .timeToLive(TEST_LONG)
                .build();
    }

    public static Request getTestRequest() {
        return Request.builder()
                .vin(TEST_STRING)
                .build();
    }

    public static feign.Request getTestFeignRequest() {
        return feign.Request.create(
                feign.Request.HttpMethod.POST,
                TEST_STRING,
                new HashMap<>(),
                feign.Request.Body.create(TEST_STRING, StandardCharsets.UTF_8),
                new RequestTemplate()
        );
    }

}
