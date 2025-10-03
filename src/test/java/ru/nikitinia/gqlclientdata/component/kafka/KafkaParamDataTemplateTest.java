package ru.nikitinia.gqlclientdata.component.kafka;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_LONG;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {KafkaGraphQlTemplate.class})
class KafkaParamDataTemplateTest {

    private final ByteArrayOutputStream outputStream =
            new ByteArrayOutputStream();

    @Autowired
    private KafkaGraphQlTemplate kafkaGraphQlTemplate;

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    void checkKafkaOnlineTemplate() {
        assertThat(kafkaGraphQlTemplate)
                .hasFieldOrPropertyWithValue("kafkaTemplate", kafkaTemplate)
        ;
    }

    @Test
    void sendVinDataAsync_shouldGetResult() {
        final String topic = TEST_STRING;
        final String key = TEST_STRING;
        final DataPackage dataPackage = TestData.getDataPackage();

        SendResult<String, Object> sendResult = mock(SendResult.class);

        RecordMetadata recordMetadata = mock(RecordMetadata.class);

        when(sendResult.getRecordMetadata())
                .thenReturn(recordMetadata);

        when(recordMetadata.offset())
                .thenReturn(TEST_LONG);

        CompletableFuture<SendResult<String, Object>> future =
                CompletableFuture.completedFuture(sendResult);

        when(kafkaTemplate.send(topic, key, dataPackage))
                .thenReturn(future);

        assertThat(kafkaGraphQlTemplate.sendDataAsync(topic, key, dataPackage).block())
                .isNull();

        assertThat(outputStream.toString().trim())
                .contains("message")
                .contains(dataPackage.toString())
                .contains("wih key")
                .contains(key)
                .contains("was put in offset")
                .contains(String.valueOf(TEST_LONG));

        verify(kafkaTemplate).send(topic, key, dataPackage);
        verify(sendResult).getRecordMetadata();
        verify(recordMetadata).offset();

    }

    @Test
    void sendVinDataAsync_thrownException() {
        final String topic = TEST_STRING;
        final String key = TEST_STRING;
        final DataPackage dataPackage = TestData.getDataPackage();
        final RuntimeException exception = new RuntimeException(TEST_STRING);

        when(kafkaTemplate.send(topic, key, dataPackage))
                .thenThrow(exception);

        assertThat(kafkaGraphQlTemplate.sendDataAsync(topic, key, dataPackage).block())
                .isNull();

        assertThat(outputStream.toString().trim())
                .contains("message wih key")
                .contains(key)
                .contains("was not sent. Exception message:")
                .contains(exception.getMessage());

        verify(kafkaTemplate).send(topic, key, dataPackage);

    }

}