package ru.nikitinia.gqlclientdata.clients.graphql.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.nikitinia.gqlclientdata.clients.graphql.config.GraphQlConfig;
import ru.nikitinia.gqlclientdata.clients.graphql.dictionary.GraphQlClientStructure;
import ru.nikitinia.gqlclientdata.clients.graphql.handle.ErrorMessageProcessing;
import ru.nikitinia.gqlclientdata.component.properties.clients.ClientCustomProperties;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;

import java.util.Map;

import static ru.nikitinia.gqlclientdata.util.Constant.BusinessData.GraphQlRequestVariables.ACCESS_ID;
import static ru.nikitinia.gqlclientdata.util.Constant.BusinessData.GraphQlRequestVariables.VIN;

@Service
@RequiredArgsConstructor
@Slf4j
@EnableConfigurationProperties(value = ClientCustomProperties.class)
public class GraphQlClientService {

    private final GraphQlConfig graphQlConfig;
    private final ClientCustomProperties clientCustomProperties;
    private final ErrorMessageProcessing errorMessageProcessing;

    public Mono<DataPackage> dataCarHistoryByVin(String vin) {

        final Map<String, Object> variables = Map.of(
                ACCESS_ID, clientCustomProperties.connectionData().accessId(),
                VIN, vin
        );

        return graphQlConfig.graphQlClientConnection()
                .document(GraphQlClientStructure.DATA.getDocumentWithVariables())
                .variables(variables)
                .retrieve(GraphQlClientStructure.DATA.getPath())
                .toEntity(DataPackage.class)
                .doOnError(errorMessageProcessing::handleMessageError);
    }

}
