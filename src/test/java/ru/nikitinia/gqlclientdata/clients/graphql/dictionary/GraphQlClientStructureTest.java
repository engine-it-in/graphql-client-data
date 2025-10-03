package ru.nikitinia.gqlclientdata.clients.graphql.dictionary;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class GraphQlClientStructureTest {

    @ParameterizedTest
    @EnumSource(GraphQlClientStructure.class)
    void getDocumentWithVariables(GraphQlClientStructure graphQlClientStructure) {
        assertThat(Arrays.stream(GraphQlClientStructure.values()).map(GraphQlClientStructure::getDocumentWithVariables).toList())
                .contains(graphQlClientStructure.getDocumentWithVariables());
    }

    @ParameterizedTest
    @EnumSource(GraphQlClientStructure.class)
    void getPath(GraphQlClientStructure graphQlClientStructure) {
        assertThat(Arrays.stream(GraphQlClientStructure.values()).map(GraphQlClientStructure::getPath).toList())
                .contains(graphQlClientStructure.getPath());
    }

}