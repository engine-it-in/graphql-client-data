package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;

@Configuration
public class ErrorMessageProcessing {

    public Mono<Void> handleMessageError(Throwable throwable) {
        return Mono.error(new GraphQlServerException(throwable.getMessage()));
    }

}
