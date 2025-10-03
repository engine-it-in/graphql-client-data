package ru.nikitinia.gqlclientdata.component.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.nikitinia.gqlclientdata.component.properties.kafka.KafkaCustomProperties;

import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_INT;

@ExtendWith(SpringExtension.class)
class KafkaProducerConfigTest {

    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private KafkaProperties kafkaProperties;

    @MockitoBean
    private KafkaCustomProperties kafkaCustomProperties;

    @MockitoBean
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        kafkaProducerConfig = new KafkaProducerConfig(kafkaProperties, kafkaCustomProperties, objectMapper);
    }

    @Test
    void checkKafkaProducerConfig() {
        assertThat(kafkaProducerConfig)
                .hasFieldOrPropertyWithValue("kafkaProperties", kafkaProperties)
                .hasFieldOrPropertyWithValue("kafkaCustomProperties", kafkaCustomProperties)
                .hasFieldOrPropertyWithValue("objectMapper", objectMapper)
        ;
    }

    @Test
    void producerFactory_shouldReturnResult() {

        final Integer requestTimeoutMs = TEST_INT;

        when(kafkaProperties.buildProducerProperties())
                .thenReturn(new HashMap<String, Object>());

        when(kafkaCustomProperties.requestTimeoutMs())
                .thenReturn(requestTimeoutMs);

        assertThat(kafkaProducerConfig.producerFactory())
                .isInstanceOfSatisfying(DefaultKafkaProducerFactory.class, producerFactory -> {

                    assertThat(producerFactory.getConfigurationProperties().get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG))
                            .isEqualTo(StringSerializer.class);

                    assertThat(producerFactory.getConfigurationProperties().get(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG))
                            .isEqualTo(JsonSerializer.class);

                    assertThat(producerFactory.getConfigurationProperties().get(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG))
                            .isEqualTo(requestTimeoutMs);

                    assertThat(producerFactory.getValueSerializer())
                            .isInstanceOfSatisfying(JsonSerializer.class, jsonSerializer ->

                                    assertThat(jsonSerializer)
                                            .hasFieldOrPropertyWithValue("objectMapper", objectMapper)
                            );

                });

        verify(kafkaProperties).buildProducerProperties();
        verify(kafkaCustomProperties).requestTimeoutMs();

    }

    @Test
    void kafkaTemplate_shouldReturnResult() {

        ProducerFactory<String, Object> producerFactory = kafkaProducerConfig.producerFactory();

        assertThat(kafkaProducerConfig.kafkaTemplate(producerFactory))
                .isInstanceOfSatisfying(KafkaTemplate.class, kafkaTemplate ->
                        assertThat(kafkaTemplate.getProducerFactory())
                                .isEqualTo(producerFactory)
                );

    }

}