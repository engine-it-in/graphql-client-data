package ru.nikitinia.gqlclientdata.model.gql;

import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.List;

@Builder
public record ParamData(
        List<Value> value,
        Boolean success,
        String status,
        OffsetDateTime checkDateTime,
        OffsetDateTime createdDateTime
) {
}
