package ru.nikitinia.gqlclientdata.clients.graphql.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.web.reactive.function.client.WebClient;
import ru.alfastrah.odm.authpartnerstarter.provider.service.AuthService;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.clients.Settings;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@ExtendWith(MockitoExtension.class)
class GraphQlConfigTest {

    private GraphQlConfig graphQlConfig;

    @Mock
    private WebClientConfig webClientConfig;

    @Mock
    private AuthService authService;

    @Mock
    private ClientCustomProperties clientCustomProperties;

    @BeforeEach
    void setUp() {
        graphQlConfig =
                new GraphQlConfig(webClientConfig, authService, clientCustomProperties);
    }

    @Test
    void checkGraphQlConfig() {
        assertThat(graphQlConfig)
                .hasFieldOrPropertyWithValue("webClientConfig", webClientConfig)
                .hasFieldOrPropertyWithValue("authService", authService)
                .hasFieldOrPropertyWithValue("clientCustomProperties", clientCustomProperties)
        ;
    }

    @Test
    void graphQlClientConnection_shouldReturnConfig() {
        final String url = TEST_STRING;
        final String token = TEST_STRING;
        final WebClient webClient = WebClient.builder().build();
        final Settings settings = TestData.getTestSettings();

        when(webClientConfig.createConnection())
                .thenReturn(webClient);

        when(clientCustomProperties.settings())
                .thenReturn(settings);

        when(authService.getBearerToken(settings.systemName()))
                .thenReturn(token);

        assertThat(graphQlConfig.graphQlClientConnection())
                .isInstanceOf(HttpGraphQlClient.class);

        verify(webClientConfig).createConnection();
        verify(clientCustomProperties).settings();
        verify(authService).getBearerToken(settings.systemName());
    }

}