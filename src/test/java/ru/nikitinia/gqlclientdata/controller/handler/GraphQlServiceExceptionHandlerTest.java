package ru.nikitinia.gqlclientdata.controller.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import ru.alfastrah.odm.authpartnerstarter.provider.exception.AuthConnectException;
import ru.alfastrah.odm.authpartnerstarter.provider.exception.AuthProcessingException;
import ru.nikitinia.gqlclientdata.controller.GraphQlServiceController;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlClientException;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;
import ru.nikitinia.gqlclientdata.model.request.Request;
import ru.nikitinia.gqlclientdata.service.GraphQlService;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.net.URI;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.nikitinia.gqlclientdata.util.Constant.ConnectionData.PATH;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.AuthExceptionFormatterText.AUTH_PROBLEM_WITH_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.ExceptionFormatterText.GRAPH_QL_CLIENT_EXCEPTION_TEXT_WITH_CODE_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.TestConstant.MainValue.*;
import static ru.nikitinia.gqlclientdata.util.TestData.getTestFeignRequest;

@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = GraphQlServiceController.class)
class GraphQlServiceExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GraphQlService graphQlService;

    @ParameterizedTest
    @MethodSource("provideExceptionData")
    @WithMockUser
    void handleException(RuntimeException exception) throws Exception {
        final Request request = TestData.getTestRequest();

        when(graphQlService.processingData(request))
                .thenThrow(exception);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(
                        result ->
                                assertThat(result.getResponse().getContentAsString())
                                        .containsPattern(PATTER_UUID)
                                        .contains(
                                                String.format(
                                                        GRAPH_QL_CLIENT_EXCEPTION_TEXT_WITH_CODE_MESSAGE,
                                                        exception.getMessage()
                                                )

                                        )
                );


        verify(graphQlService).processingData(request);

    }

    private static Stream<Arguments> provideExceptionData() {
        return Stream.of(
                Arguments.of(new GraphQlClientException(TEST_STRING)),
                Arguments.of(new GraphQlServerException(TEST_STRING)),
                Arguments.of(new WebClientRequestException(new Exception(TEST_STRING), HttpMethod.POST, URI.create(TEST_STRING), HttpHeaders.EMPTY))
        );
    }

    @ParameterizedTest
    @MethodSource("provideAuthExceptionData")
    @WithMockUser
    void handleAuthConnectionException(RuntimeException exception) throws Exception {
        final Request request = TestData.getTestRequest();

        when(graphQlService.processingData(request))
                .thenThrow(exception);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isForbidden())
                .andExpect(
                        result ->
                                assertThat(result.getResponse().getContentAsString())
                                        .containsPattern(PATTER_UUID)
                                        .contains(
                                                String.format(
                                                        AUTH_PROBLEM_WITH_MESSAGE,
                                                        exception.getMessage()
                                                )

                                        )
                );


        verify(graphQlService).processingData(request);

    }

    private static Stream<Arguments> provideAuthExceptionData() {
        return Stream.of(
                Arguments.of(new AuthConnectException(400, TEST_STRING, feign.Request.HttpMethod.POST, TEST_LONG, getTestFeignRequest())),
                Arguments.of(new AuthProcessingException(TEST_STRING))

        );
    }

}