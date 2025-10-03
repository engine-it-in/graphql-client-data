package ru.nikitinia.gqlclientdata.component.properties.clients;

import lombok.Builder;

@Builder
public record Service(
        String url
) {
}
