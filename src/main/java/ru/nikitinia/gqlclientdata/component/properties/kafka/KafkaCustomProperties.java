package ru.nikitinia.gqlclientdata.component.properties.kafka;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Builder
@ConfigurationProperties(value = "kafka-data")
public record KafkaCustomProperties(

        String topic,
        Integer requestTimeoutMs

) {
}
