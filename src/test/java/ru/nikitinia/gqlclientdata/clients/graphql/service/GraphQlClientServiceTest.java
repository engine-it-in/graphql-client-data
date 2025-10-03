package ru.nikitinia.gqlclientdata.clients.graphql.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.graphql.client.GraphQlTransportException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.alfastrah.odm.authpartnerstarter.provider.client.AuthFeignClient;
import ru.alfastrah.odm.authpartnerstarter.provider.service.AuthService;
import ru.nikitinia.gqlclientdata.clients.graphql.dictionary.GraphQlClientStructure;
import ru.nikitinia.gqlclientdata.clients.graphql.handle.ErrorMessageProcessing;
import ru.nikitinia.gqlclientdata.component.kafka.KafkaProducerConfig;
import ru.nikitinia.gqlclientdata.model.gql.Data;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.ExceptionFormatterText.HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.TextMessage.GRAPH_QL_CLIENT_CLIENT_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.TEST_STRING;

@SpringBootTest
@TestPropertySource(properties = {
        "clients.data.service.url=http://localhost:${wiremock.server.port}",
        "clients.data.connectionData.accessId=accessId",
        "clients.data.settings.connectCreateTimeoutMillis=1000",
        "clients.data.settings.responseGetTimeMillis=1000",
        "clients.data.settings.readTimeMillis=1000",
        "clients.data.settings.writeTimeMillis=1000",
        "clients.data.settings.followRedirect=true",
        "clients.data.settings.systemName=string",
        "clients.data.settings.wiretap=true",
        "partner-attributes.cacheTokenTimeToLiveSeconds=1",
        "partner-attributes.systemDataList[0].string=string",
})
@AutoConfigureWireMock
class GraphQlClientServiceTest {

    @Autowired
    private GraphQlClientService graphQlClientService;

    @MockitoBean
    private ErrorMessageProcessing errorMessageProcessing;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private KafkaProducerConfig kafkaProducerConfig;

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private AuthFeignClient authFeignClient;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void dataCarHistoryByVin_shouldReturnResult() throws JsonProcessingException {

        final String vin = TEST_STRING;

        String prettyGraphQlQuery =
                GraphQlClientStructure.DATA.getDocumentWithVariables()
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n");

        String requestBody = String.format(
                "{\"query\":\"%s\",\"variables\":{\"accessId\":\"accessId\",\"vin\":\"%s\"}}",
                prettyGraphQlQuery,
                vin
        );

        Data data = TestData.getTestCarHistoryData();

        Map<String, Data> responseBody = Map.of(
                "data", data
        );

        stubFor(post("/")
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(MediaType.APPLICATION_JSON_VALUE))
                .withRequestBody(equalToJson(requestBody))
                .willReturn(
                        aResponse()
                                .withStatus(HttpStatus.OK.value())
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .withBody(objectMapper.writeValueAsString(responseBody))
                )
        );

        assertThat(graphQlClientService.dataCarHistoryByVin(vin).block())
                .usingRecursiveComparison()
                .isEqualTo(data.getDataPackage());

        WireMock.verify(postRequestedFor(urlEqualTo("/")));

    }

    @Test
    void dataCarHistoryByVin_shouldThrownException() throws JsonProcessingException {

        final String vin = TEST_STRING;
        final String errorMessageGraphQl = TEST_STRING;

        String prettyGraphQlQuery =
                GraphQlClientStructure.DATA.getDocumentWithVariables()
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n");

        String requestBody = String.format(
                "{\"query\":\"%s\",\"variables\":{\"accessId\":\"accessId\",\"vin\":\"%s\"}}",
                prettyGraphQlQuery,
                vin
        );

        Data data = TestData.getTestCarHistoryData();

        Map<String, Object> responseBody = Map.of(
                "data", data.getDataPackage().paramData().value()
        );

        stubFor(post("/")
                .withHeader(HttpHeaders.CONTENT_TYPE, equalTo(MediaType.APPLICATION_JSON_VALUE))
                .withRequestBody(equalToJson(requestBody))
                .willReturn(
                        aResponse()
                                .withStatus(HttpStatus.BAD_REQUEST.value())
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                                .withBody(errorMessageGraphQl)
                )
        );

        String errorMessage = String.format(
                HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY,
                GRAPH_QL_CLIENT_CLIENT_MESSAGE,
                HttpStatus.BAD_REQUEST,
                TEST_STRING
        );


        assertThatThrownBy(() -> graphQlClientService.dataCarHistoryByVin(vin).block())
                .isInstanceOf(GraphQlTransportException.class)
                .hasMessageContaining(errorMessage)
        ;

        WireMock.verify(postRequestedFor(urlEqualTo("/")));

    }

}