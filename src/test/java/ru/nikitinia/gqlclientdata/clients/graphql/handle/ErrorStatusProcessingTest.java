package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.reactive.function.client.ClientResponse;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlClientException;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.ExceptionFormatterText.HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.EMPTY_BODY;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;
import static wiremock.com.github.jknack.handlebars.internal.lang3.StringUtils.EMPTY;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {ErrorStatusProcessing.class})
class ErrorStatusProcessingTest {

    @Autowired
    private ErrorStatusProcessing errorStatusProcessing;

    private static Stream<Arguments> provideTestData() {
        return Stream.of(
                Arguments.of(400, TEST_STRING, new GraphQlClientException(EMPTY)),
                Arguments.of(425, TEST_STRING, new GraphQlClientException(EMPTY)),
                Arguments.of(450, TEST_STRING, new GraphQlClientException(EMPTY)),
                Arguments.of(475, TEST_STRING, new GraphQlClientException(EMPTY)),
                Arguments.of(499, TEST_STRING, new GraphQlClientException(EMPTY)),
                Arguments.of(500, TEST_STRING, new GraphQlServerException(EMPTY)),
                Arguments.of(525, TEST_STRING, new GraphQlServerException(EMPTY)),
                Arguments.of(550, TEST_STRING, new GraphQlServerException(EMPTY)),
                Arguments.of(575, TEST_STRING, new GraphQlServerException(EMPTY)),
                Arguments.of(599, TEST_STRING, new GraphQlServerException(EMPTY))
        );
    }

    private static Stream<Arguments> provideTestDataForEmpty() {
        return Stream.of(
                Arguments.of(400, new GraphQlClientException(EMPTY)),
                Arguments.of(400, new GraphQlClientException(EMPTY)),
                Arguments.of(425, new GraphQlClientException(EMPTY)),
                Arguments.of(450, new GraphQlClientException(EMPTY)),
                Arguments.of(475, new GraphQlClientException(EMPTY)),
                Arguments.of(499, new GraphQlClientException(EMPTY)),
                Arguments.of(500, new GraphQlServerException(EMPTY)),
                Arguments.of(525, new GraphQlServerException(EMPTY)),
                Arguments.of(550, new GraphQlServerException(EMPTY)),
                Arguments.of(575, new GraphQlServerException(EMPTY)),
                Arguments.of(599, new GraphQlServerException(EMPTY))
        );
    }

    @Test
    void checkErrorProcessing() {
        assertThat(errorStatusProcessing)
                .hasAllNullFieldsOrProperties();
    }

    @ParameterizedTest
    @MethodSource("provideTestData")
    void handleErrorResponse(int status, String body, Exception exception) {

        final ClientResponse clientResponse =
                ClientResponse.create(HttpStatusCode.valueOf(status))
                        .body(body)
                        .build();

        final String errorType = TEST_STRING;

        assertThatThrownBy(() -> errorStatusProcessing.handleErrorResponse(clientResponse, errorType).block())
                .isInstanceOfSatisfying(exception.getClass(), e ->

                        assertThat(e.getMessage())
                                .isEqualTo(String.format(
                                                HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY,
                                                errorType,
                                                clientResponse.statusCode(),
                                                clientResponse.bodyToMono(String.class).block()
                                        )
                                )

                );
    }

    @ParameterizedTest
    @MethodSource("provideTestDataForEmpty")
    void handleErrorResponseEmpty(int status, Exception exception) {

        final ClientResponse clientResponse =
                ClientResponse.create(HttpStatusCode.valueOf(status))
                        .build();

        final String errorType = TEST_STRING;

        assertThatThrownBy(() -> errorStatusProcessing.handleErrorResponse(clientResponse, errorType).block())
                .isInstanceOfSatisfying(exception.getClass(), e ->

                        assertThat(e.getMessage())
                                .isEqualTo(String.format(
                                                HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY,
                                                errorType,
                                                clientResponse.statusCode(),
                                                EMPTY_BODY
                                        )
                                )

                );
    }

}