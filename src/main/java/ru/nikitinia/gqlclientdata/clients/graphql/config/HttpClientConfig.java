package ru.nikitinia.gqlclientdata.clients.graphql.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.netty.http.client.HttpClient;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.component.properties.clients.Settings;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class HttpClientConfig {

    private final ClientCustomProperties clientCustomProperties;

    @Bean
    public HttpClient getHttpClient() {

        final Settings settings = clientCustomProperties.settings();

        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, settings.connectCreateTimeoutMillis())
                .responseTimeout(Duration.ofMillis(settings.responseGetTimeMillis()))
                .followRedirect(settings.followRedirect())
                .wiretap(settings.wiretap())
                .doOnConnected(connection ->
                        connection
                                .addHandlerLast(
                                        new ReadTimeoutHandler(
                                                settings.readTimeMillis(),
                                                TimeUnit.MILLISECONDS)
                                )
                                .addHandlerLast(
                                        new WriteTimeoutHandler(
                                                settings.writeTimeMillis(),
                                                TimeUnit.MILLISECONDS)
                                )
                );
    }

}
