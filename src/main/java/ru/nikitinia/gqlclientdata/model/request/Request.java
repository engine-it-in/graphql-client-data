package ru.nikitinia.gqlclientdata.model.request;

import lombok.Builder;

@Builder
public record Request(
        String vin
) {
}
