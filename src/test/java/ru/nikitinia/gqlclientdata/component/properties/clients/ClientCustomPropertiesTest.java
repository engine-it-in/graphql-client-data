package ru.nikitinia.gqlclientdata.component.properties.clients;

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
                "partner-attributes.systemDataList[0].string=string",
                "partner-attributes.systemDataList[0].string=string",
                "clients.data.service.url=string",
                "clients.data.settings.systemName=string",
                "clients.data.connectionData.accessId=string",
                "clients.data.settings.connectCreateTimeoutMillis=1",
                "clients.data.settings.responseGetTimeMillis=1",
                "clients.data.settings.readTimeMillis=1",
                "clients.data.settings.writeTimeMillis=1",
                "clients.data.settings.followRedirect=true",
                "clients.data.settings.systemName=string",
                "clients.data.settings.wiretap=true"
        }
)
class ClientCustomPropertiesTest {

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private AuthFeignService authFeignService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ClientCustomProperties clientCustomProperties;

    private final ClientCustomProperties clientCustomPropertiesData =
            TestData.getTestCustomProperties();

    @Test
    void checkCustomProperties() {
        assertThat(clientCustomProperties)
                .isEqualTo(clientCustomPropertiesData);
    }

}