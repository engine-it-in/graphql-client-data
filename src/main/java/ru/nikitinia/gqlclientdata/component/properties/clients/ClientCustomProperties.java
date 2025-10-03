package ru.nikitinia.gqlclientdata.component.properties.clients;

import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Builder
@ConfigurationProperties(value = "clients.data")
public record ClientCustomProperties(
        Service service,
        ConnectionData connectionData,
        Settings settings
) {
}
