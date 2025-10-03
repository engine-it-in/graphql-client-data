package ru.nikitinia.gqlclientdata.clients.graphql.config;

import io.netty.channel.ChannelOption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.netty.http.client.HttpClient;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.clients.Settings;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HttpClientConfigTest {

    private HttpClientConfig httpClientConfig;

    @Mock
    private ClientCustomProperties clientCustomProperties;

    @BeforeEach
    void setUp() {
        httpClientConfig = new HttpClientConfig(clientCustomProperties);
    }

    @Test
    void checkHttpClientConfig() {
        assertThat(httpClientConfig)
                .hasFieldOrPropertyWithValue("clientCustomProperties", clientCustomProperties)
        ;
    }

    @Test
    void getHttpClient_shouldReturnClient() {
        final Settings settings = TestData.getTestSettings();

        when(clientCustomProperties.settings())
                .thenReturn(settings);

        assertThat(httpClientConfig.getHttpClient())
                .isInstanceOfSatisfying(HttpClient.class, httpClient -> {

                    assertThat(httpClient.configuration().options())
                            .containsKey(ChannelOption.CONNECT_TIMEOUT_MILLIS);

                    assertThat(httpClient.configuration().responseTimeout())
                            .isEqualTo(Duration.ofMillis(settings.responseGetTimeMillis()));

                });


        verify(clientCustomProperties).settings();
    }

}