package ru.nikitinia.gqlclientdata;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.alfastrah.odm.authpartnerstarter.provider.client.AuthFeignService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducerConfig;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "partner-attributes.cacheTokenTimeToLiveSeconds=1",
        "partner-attributes.systemDataList[0].systemName=string",
        "partner-attributes.systemDataList[0].string=string",
        "partner-attributes.systemDataList[0].uri=string",
        "clients.autoonline.service.url=string",
        "clients.autoonline.settings.systemName=string",
        "clients.autoonline.settings.connectCreateTimeoutMillis=1000",
        "clients.autoonline.settings.responseGetTimeMillis=1",
})
class GraphQlClientDataAppTest {

    @Autowired
    private GraphQlClientDataApp app;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private AuthFeignService authFeignService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void checkKaskoContractCheckApp() {

        assertThat(app)
                .isNotNull();

    }

}