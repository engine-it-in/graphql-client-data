package ru.nikitinia.gqlclientdata.component.properties.clients;

import org.junit.jupiter.api.Test;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    private final Settings settings =
            TestData.getTestSettings();

    @Test
    void checkSettings() {
        assertThat(settings)
                .hasFieldOrPropertyWithValue("connectCreateTimeoutMillis", settings.connectCreateTimeoutMillis())
                .hasFieldOrPropertyWithValue("responseGetTimeMillis", settings.responseGetTimeMillis())
                .hasFieldOrPropertyWithValue("readTimeMillis", settings.readTimeMillis())
                .hasFieldOrPropertyWithValue("writeTimeMillis", settings.writeTimeMillis())
                .hasFieldOrPropertyWithValue("followRedirect", settings.followRedirect())
                .hasFieldOrPropertyWithValue("systemName", settings.systemName())
                .hasFieldOrPropertyWithValue("wiretap", settings.wiretap())
        ;
    }

}