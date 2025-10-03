package ru.nikitinia.gqlclientdata.component.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.component.properties.kafka.KafkaCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;

@Slf4j
@RequiredArgsConstructor
@Component
@EnableConfigurationProperties(value = KafkaCustomProperties.class)
public class KafkaProducer {

    private final KafkaGraphQlTemplate kafkaGraphQlTemplate;
    private final KafkaCustomProperties kafkaCustomProperties;

    public Mono<Void> sendDataAsync(String key, DataPackage dataPackage) {
        return kafkaGraphQlTemplate.sendDataAsync(
                kafkaCustomProperties.topic(),
                key,
                dataPackage
        );
    }
}
