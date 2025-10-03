package ru.nikitinia.gqlclientdata.component.properties.clients;

import org.junit.jupiter.api.Test;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceTest {

    private final Service service =
            TestData.getTestService();

    @Test
    void checkService() {
        assertThat(service)
                .hasFieldOrPropertyWithValue("url", service.url());
    }

}