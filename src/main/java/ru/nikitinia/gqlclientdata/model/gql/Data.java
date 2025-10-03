package ru.nikitinia.gqlclientdata.model.gql;

import lombok.Builder;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;

@Builder
public record Data(
        DataPackage getDataPackage
) {
}
