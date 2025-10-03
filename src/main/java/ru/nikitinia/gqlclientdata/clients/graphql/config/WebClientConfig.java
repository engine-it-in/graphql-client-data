package ru.nikitinia.gqlclientdata.clients.graphql.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import ru.nikitinia.gqlclientdata.clients.graphql.handle.GraphQlClientMessageHandler;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(value = ClientCustomProperties.class)
public class WebClientConfig {

    private final GraphQlClientMessageHandler graphQlClientMessageHandler;
    private final ClientCustomProperties clientCustomProperties;
    private final HttpClientConfig httpClientConfig;


    @Bean
    public WebClient createConnection() {

        return WebClient.builder()
                .baseUrl(clientCustomProperties.service().url())
                .clientConnector(new ReactorClientHttpConnector(httpClientConfig.getHttpClient()))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .filter(graphQlClientMessageHandler.errorHandler())
                .build();
    }

}