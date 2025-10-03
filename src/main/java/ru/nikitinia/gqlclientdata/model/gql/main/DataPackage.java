package ru.nikitinia.gqlclientdata.model.gql.main;

import lombok.Builder;
import ru.nikitinia.gqlclientdata.model.gql.ParamData;

@Builder
public record DataPackage(
        ParamData paramData
) {
}
