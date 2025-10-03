package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlClientException;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;

import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.ExceptionFormatterText.HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.EMPTY_BODY;

@Component
public class ErrorStatusProcessing {

    public Mono<ClientResponse> handleErrorResponse(ClientResponse clientResponse, String errorType) {
        HttpStatusCode status = clientResponse.statusCode();

        Mono<String> bodyString = clientResponse.bodyToMono(String.class)
                .defaultIfEmpty(EMPTY_BODY);

        return bodyString.flatMap(responseBody -> {

            String errorMessage = String.format(
                    HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY,
                    errorType,
                    status,
                    responseBody
            );

            if (status.is4xxClientError()) {
                return Mono.error(new GraphQlClientException(errorMessage));
            } else {
                return Mono.error(new GraphQlServerException(errorMessage));
            }

        });

    }

}
