package ru.nikitinia.gqlclientdata.component.properties.clients;

import lombok.Builder;

@Builder
public record Settings(
        Integer connectCreateTimeoutMillis,
        Long responseGetTimeMillis,
        Long readTimeMillis,
        Long writeTimeMillis,
        boolean followRedirect,
        String systemName,
        boolean wiretap

) {
}
