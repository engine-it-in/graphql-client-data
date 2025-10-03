package ru.nikitinia.gqlclientdata.clients.graphql.dictionary;

import lombok.AllArgsConstructor;
import lombok.Getter;

import static ru.nikitinia.gqlclientdata.util.Constant.BusinessData.GraphQlRequestDataLevel.DATA_LEVEL;

@AllArgsConstructor
@Getter
public enum GraphQlClientStructure {

    DATA(
            """
                        query GetData ($vin: String!, $accessId: String!) {
                             getData(
                                 vin: $vin,
                                 accessId: $accessId
                                 ) {
                                 paramData
                             }
                         }
                    """,
            DATA_LEVEL
    );

    private final String documentWithVariables;
    private final String path;

}
