package ru.nikitinia.gqlclientdata.controller;


import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.api.ErrorMessage;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;
import ru.nikitinia.gqlclientdata.model.request.Request;
import ru.nikitinia.gqlclientdata.service.GraphQlService;

import static ru.nikitinia.gqlclientdata.util.Constant.ConnectionData.PATH;
import static ru.nikitinia.gqlclientdata.util.Constant.ControllerTimedMetrics.TIME_METRIC_DESCRIPTION;
import static ru.nikitinia.gqlclientdata.util.Constant.ControllerTimedMetrics.TIME_METRIC_NAME;

@Tag(name = "Сервис обработки данных")
@RestController
@RequiredArgsConstructor
@Timed(
        value = TIME_METRIC_NAME,
        description = TIME_METRIC_DESCRIPTION
)
@Slf4j
public class GraphQlServiceController {

    private final GraphQlService graphQlService;

    @Operation(
            tags = "Обработка данных по ТС",
            description = "Предоставление данных по вторичным ТС",
            summary = "В ответ набор информации",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Ok",
                            content = @Content(schema = @Schema(implementation = DataPackage.class))),
                    @ApiResponse(
                            responseCode = "4XX",
                            description = "Сlient error",
                            content = @Content(schema = @Schema(implementation = ErrorMessage.class))),
                    @ApiResponse(
                            responseCode = "5XX",
                            description = "Server error",
                            content = @Content(schema = @Schema(implementation = ErrorMessage.class)))
            }
    )
    @PostMapping(
            value = PATH,
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public DataPackage processingData(@RequestBody Request request) {
        return graphQlService.processingData(request);
    }
}
