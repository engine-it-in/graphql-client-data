package ru.nikitinia.gqlclientdata.clients.graphql.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import ru.nikitinia.gqlclientdata.clients.graphql.handle.GraphQlClientMessageHandler;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.clients.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(MockitoExtension.class)
class WebClientConfigTest {

    private WebClientConfig webClientConfig;

    @Mock
    private GraphQlClientMessageHandler graphQlClientMessageHandler;

    @Mock
    private ClientCustomProperties clientCustomProperties;

    @Mock
    private HttpClientConfig httpClientConfig;

    @BeforeEach
    void setUp() {

        webClientConfig = new WebClientConfig(graphQlClientMessageHandler, clientCustomProperties, httpClientConfig);

    }

    @Test
    void checkWebClientConfig() {
        assertThat(webClientConfig)
                .hasFieldOrPropertyWithValue("graphQlClientMessageHandler", graphQlClientMessageHandler)
                .hasFieldOrPropertyWithValue("clientCustomProperties", clientCustomProperties)
                .hasFieldOrPropertyWithValue("httpClientConfig", httpClientConfig)
        ;
    }

    @Test
    void create_shouldReturnWebClient() {
        final String url = TEST_STRING;
        final ExchangeFilterFunction exchangeFilterFunction = mock(ExchangeFilterFunction.class);
        final HttpClient httpClient = mock(HttpClient.class);

        when(httpClientConfig.getHttpClient())
                .thenReturn(httpClient);

        when(graphQlClientMessageHandler.errorHandler())
                .thenReturn(exchangeFilterFunction);

        when(clientCustomProperties.service())
                .thenReturn(Service.builder().url(url).build());

        assertThat(webClientConfig.createConnection())
                .isInstanceOfSatisfying(WebClient.class, webClient -> {

                    assertThat(
                            ReflectionTestUtils.getField(
                                    ReflectionTestUtils.getField(webClient, "builder"),
                                    "baseUrl")
                    )
                            .isEqualTo(url);

                    assertThat(
                            ReflectionTestUtils.getField(
                                    ReflectionTestUtils.getField(webClient, "builder"),
                                    "connector")
                    )
                            .isInstanceOf(ReactorClientHttpConnector.class);

                    assertThat((HttpClient)
                            ReflectionTestUtils.getField(
                                    ReflectionTestUtils.getField(
                                            ReflectionTestUtils.getField(webClient, "builder"),
                                            "connector"),
                                    "httpClient")
                    )
                            .isInstanceOfSatisfying(HttpClient.class, httpClientData ->

                                    assertThat(httpClientData)
                                            .usingRecursiveComparison()
                                            .isEqualTo(httpClient)

                            );


                });

        verify(httpClientConfig).getHttpClient();
        verify(graphQlClientMessageHandler).errorHandler();
        verify(clientCustomProperties).service();

    }

}