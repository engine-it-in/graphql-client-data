package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.GRAPH_QL_CLIENT_CLIENT_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.GRAPH_QL_CLIENT_SERVER_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {GraphQlClientMessageHandler.class})
class GraphQlClientMessageHandlerTest {

    @Autowired
    private GraphQlClientMessageHandler graphQlClientMessageHandler;

    @MockitoBean
    private ErrorStatusProcessing errorStatusProcessing;

    @Test
    void checkMessageHandler() {
        assertThat(graphQlClientMessageHandler)
                .hasFieldOrPropertyWithValue("errorStatusProcessing", errorStatusProcessing);
    }

    @ParameterizedTest
    @MethodSource("provideTestData")
    void errorHandler_shouldHandleClientAndServerError(int status, String text) {

        final ClientResponse clientResponse =
                ClientResponse.create(HttpStatusCode.valueOf(status))
                        .build();

        final ClientRequest clientRequest =
                ClientRequest.create(HttpMethod.POST, URI.create(TEST_STRING))
                        .build();

        when(errorStatusProcessing.handleErrorResponse(clientResponse, text))
                .thenReturn(Mono.just(clientResponse));

        assertThat(
                graphQlClientMessageHandler.errorHandler()
                        .filter(clientRequest, request -> Mono.just(clientResponse))
                        .block()
        )
                .isEqualTo(clientResponse);

        verify(errorStatusProcessing).handleErrorResponse(clientResponse, text);
    }

    private static Stream<Arguments> provideTestData() {
        return Stream.of(
                Arguments.of(400, GRAPH_QL_CLIENT_CLIENT_MESSAGE),
                Arguments.of(425, GRAPH_QL_CLIENT_CLIENT_MESSAGE),
                Arguments.of(450, GRAPH_QL_CLIENT_CLIENT_MESSAGE),
                Arguments.of(475, GRAPH_QL_CLIENT_CLIENT_MESSAGE),
                Arguments.of(499, GRAPH_QL_CLIENT_CLIENT_MESSAGE),
                Arguments.of(500, GRAPH_QL_CLIENT_SERVER_MESSAGE),
                Arguments.of(525, GRAPH_QL_CLIENT_SERVER_MESSAGE),
                Arguments.of(550, GRAPH_QL_CLIENT_SERVER_MESSAGE),
                Arguments.of(575, GRAPH_QL_CLIENT_SERVER_MESSAGE),
                Arguments.of(599, GRAPH_QL_CLIENT_SERVER_MESSAGE)
        );
    }

}