package ru.nikitinia.gqlclientdata.component.properties.kafka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.alfastrah.odm.authpartnerstarter.provider.client.AuthFeignService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducerConfig;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(
        properties = {
                "partner-attributes.cacheTokenTimeToLiveSeconds=1",
                "partner-attributes.systemDataList[0].systemName=string",
                "partner-attributes.systemDataList[0].string=string",
                "partner-attributes.systemDataList[0].uri=string",
                "clients.data.service.url=string",
                "clients.data.settings.systemName=string",
                "clients.data.settings.connectCreateTimeoutMillis=1000",
                "clients.data.settings.responseGetTimeMillis=1",
                "kafka-data.topic=string",
                "kafka-data.requestTimeoutMs=1",
        }
)
class KafkaCustomPropertiesTest {

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private AuthFeignService authFeignService;

    @Autowired
    private KafkaCustomProperties kafkaCustomProperties;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private final KafkaCustomProperties kafkaCustomPropertiesData =
            TestData.getTestKafkaCustomProperties();

    @Test
    void checkKafkaCustomProperties() {
        assertThat(kafkaCustomProperties)
                .isEqualTo(kafkaCustomPropertiesData);
    }

}