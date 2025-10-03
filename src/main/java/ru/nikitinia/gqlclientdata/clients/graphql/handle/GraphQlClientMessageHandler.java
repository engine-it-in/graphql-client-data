package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.GRAPH_QL_CLIENT_CLIENT_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.GRAPH_QL_CLIENT_SERVER_MESSAGE;

@Component
@RequiredArgsConstructor
public class GraphQlClientMessageHandler {

    public final ErrorStatusProcessing errorStatusProcessing;

    public ExchangeFilterFunction errorHandler() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
                    if (clientResponse.statusCode().is4xxClientError()) {
                        return errorStatusProcessing.handleErrorResponse(clientResponse, GRAPH_QL_CLIENT_CLIENT_MESSAGE);
                    }
                    if (clientResponse.statusCode().is5xxServerError()) {
                        return errorStatusProcessing.handleErrorResponse(clientResponse, GRAPH_QL_CLIENT_SERVER_MESSAGE);
                    } else {
                        return Mono.just(clientResponse);
                    }
                }

        );
    }

}
