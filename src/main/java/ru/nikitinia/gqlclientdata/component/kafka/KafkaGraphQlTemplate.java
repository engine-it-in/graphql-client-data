package ru.nikitinia.gqlclientdata.component.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaGraphQlTemplate {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Mono<Void> sendDataAsync(String topic, String key, DataPackage dataPackage) {
        return Mono.fromFuture(() -> kafkaTemplate.send(topic, key, dataPackage))
                .doOnSuccess(stringObjectSendResult -> log.info("message {} wih key {} was put in offset {}",
                        dataPackage,
                        key,
                        stringObjectSendResult.getRecordMetadata().offset()
                ))
                .doOnError(throwable -> log.error("message wih key {} was not sent. Exception message: {}",
                        key,
                        throwable.getMessage()
                ))
                .onErrorResume(error -> Mono.empty())
                .then();
    }

}
