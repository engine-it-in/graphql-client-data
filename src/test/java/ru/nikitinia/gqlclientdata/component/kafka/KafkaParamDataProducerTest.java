package ru.nikitinia.gqlclientdata.component.kafka;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.component.properties.kafka.KafkaCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {KafkaProducer.class})
class KafkaParamDataProducerTest {

    @Autowired
    private KafkaProducer kafkaProducer;

    @MockitoBean
    private KafkaGraphQlTemplate kafkaGraphQlTemplate;

    @MockitoBean
    private KafkaCustomProperties kafkaCustomProperties;

    @Test
    void checkKafkaOnlineProducer() {
        assertThat(kafkaProducer)
                .hasFieldOrPropertyWithValue("kafkaGraphQlTemplate", kafkaGraphQlTemplate)
                .hasFieldOrPropertyWithValue("kafkaCustomProperties", kafkaCustomProperties)
        ;
    }

    @Test
    void sendVinDataAsync_shouldReturnResponse() {
        final String topic = TEST_STRING;
        final String key = TEST_STRING;
        final DataPackage dataPackage = TestData.getDataPackage();

        when(kafkaCustomProperties.topic()).thenReturn(topic);

        when(kafkaGraphQlTemplate.sendDataAsync(topic, key, dataPackage))
                .thenReturn(Mono.empty());

        assertThat(kafkaProducer.sendDataAsync(key, dataPackage))
                .isEqualTo(Mono.empty());

        verify(kafkaCustomProperties).topic();
        verify(kafkaGraphQlTemplate).sendDataAsync(topic, key, dataPackage);
    }

}