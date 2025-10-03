package ru.nikitinia.gqlclientdata.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.alfastrah.odm.authpartnerstarter.provider.client.AuthFeignService;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducerConfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "partner-attributes.cacheTokenTimeToLiveSeconds=1",
        "partner-attributes.systemDataList[0].systemName=string",
        "partner-attributes.systemDataList[0].string=string",
        "partner-attributes.systemDataList[0].uri=string",
        "clients.data.service.url=string",
        "clients.data.settings.systemName=string",
        "clients.data.settings.connectCreateTimeoutMillis=1000",
        "clients.data.settings.responseGetTimeMillis=1",
        "management.endpoints.web.exposure.include=health, prometheus, metrics"
})
class MetricsTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private AuthFeignService authFeignService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void checkActuatorMetrics() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

    }
}
