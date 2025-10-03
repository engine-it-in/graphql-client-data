package ru.nikitinia.gqlclientdata.clients.graphql.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.http.HttpHeaders;
import ru.alfastrah.odm.authpartnerstarter.provider.service.AuthService;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(value = ClientCustomProperties.class)
public class GraphQlConfig {

    private final WebClientConfig webClientConfig;

    private final AuthService authService;

    private final ClientCustomProperties clientCustomProperties;

    @Bean
    public HttpGraphQlClient graphQlClientConnection() {
        return HttpGraphQlClient
                .builder(webClientConfig.createConnection())
                .header(
                        HttpHeaders.AUTHORIZATION,
                        authService.getBearerToken(clientCustomProperties.settings().systemName())
                )
                .build()
                ;
    }

}
