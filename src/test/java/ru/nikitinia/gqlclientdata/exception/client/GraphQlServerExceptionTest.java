package ru.nikitinia.gqlclientdata.exception.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

class GraphQlServerExceptionTest {

    private final GraphQlServerException exception =
            new GraphQlServerException(TEST_STRING);

    @Test
    void checkException() {
        assertThat(exception)
                .isInstanceOf(RuntimeException.class)
                .hasFieldOrPropertyWithValue("message", exception.getMessage())
        ;
    }

}