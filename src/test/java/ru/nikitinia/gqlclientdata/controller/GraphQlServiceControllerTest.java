package ru.nikitinia.gqlclientdata.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.request.Request;
import ru.nikitinia.gqlclientdata.service.GraphQlService;
import ru.nikitinia.gqlclientdata.util.TestData;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.nikitinia.gqlclientdata.util.Constant.ConnectionData.PATH;

@ExtendWith(SpringExtension.class)
@WebMvcTest
class GraphQlServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GraphQlService graphQlService;

    @Test
    @WithMockUser
    void processingData_shouldReturnResult() throws Exception {
        final Request request = TestData.getTestRequest();
        final DataPackage dataPackage = TestData.getDataPackage();

        when(graphQlService.processingData(request))
                .thenReturn(dataPackage);

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(dataPackage)));

        verify(graphQlService).processingData(request);

    }

    @Test
    void processingData_shouldNotAuth() throws Exception {
        final Request request = TestData.getTestRequest();

        mockMvc.perform(post(PATH)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isUnauthorized())
        ;

    }

}