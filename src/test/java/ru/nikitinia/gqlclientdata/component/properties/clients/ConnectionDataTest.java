package ru.nikitinia.gqlclientdata.component.properties.clients;

import org.junit.jupiter.api.Test;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectionDataTest {

    private final ConnectionData connectionData =
            TestData.getTestConnectionData();

    @Test
    void check() {
        assertThat(connectionData)
                .hasFieldOrPropertyWithValue("accessId", connectionData.accessId());
    }

}