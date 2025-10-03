package ru.nikitinia.gqlclientdata.clients.graphql.handle;

import graphql.GraphQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.test.StepVerifier;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {ErrorMessageProcessing.class})
class ErrorMessageProcessingTest {


    @Autowired
    private ErrorMessageProcessing errorMessageProcessing;

    private static Stream<Arguments> provideTestData() {
        return Stream.of(
                Arguments.of(new Throwable(TEST_STRING)),
                Arguments.of(new Exception(TEST_STRING)),
                Arguments.of(new RuntimeException(TEST_STRING)),
                Arguments.of(new GraphQLException(TEST_STRING))
        );
    }

    @Test
    void checkErrorMessageProcessing() {

        assertThat(errorMessageProcessing)
                .hasAllNullFieldsOrProperties();
    }

    @ParameterizedTest
    @MethodSource("provideTestData")
    void handleMessageError(Throwable throwable) {

        StepVerifier
                .create(errorMessageProcessing.handleMessageError(throwable))
                .expectErrorMatches(error ->
                        error instanceof GraphQlServerException
                        && error.getMessage().equals(throwable.getMessage())

                ).verify();

    }

}