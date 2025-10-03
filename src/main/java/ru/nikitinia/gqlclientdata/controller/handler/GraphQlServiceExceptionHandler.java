package ru.nikitinia.gqlclientdata.controller.handler;


import org.springdoc.api.ErrorMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientException;
import ru.alfastrah.odm.authpartnerstarter.provider.exception.AuthConnectException;
import ru.alfastrah.odm.authpartnerstarter.provider.exception.AuthProcessingException;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlClientException;
import ru.nikitinia.gqlclientdata.exception.client.GraphQlServerException;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.AuthExceptionFormatterText.AUTH_PROBLEM_WITH_MESSAGE;
import static ru.nikitinia.gqlclientdata.util.Constant.ExceptionText.ExceptionFormatterText.GRAPH_QL_CLIENT_EXCEPTION_TEXT_WITH_CODE_MESSAGE;

@RestControllerAdvice
public class GraphQlServiceExceptionHandler {

    @ExceptionHandler({
            GraphQlServerException.class,
            GraphQlClientException.class,
            WebClientException.class
    })
    public ResponseEntity<ErrorMessage> handleException(RuntimeException exception) {
        return ResponseEntity
                .status(UNPROCESSABLE_ENTITY)
                .body(new ErrorMessage(
                        String.format(
                                GRAPH_QL_CLIENT_EXCEPTION_TEXT_WITH_CODE_MESSAGE,
                                exception.getMessage()
                        )
                ));
    }

    @ExceptionHandler({
            AuthConnectException.class,
            AuthProcessingException.class,
    })
    public ResponseEntity<ErrorMessage> handleAuthConnectionException(RuntimeException exception) {
        return ResponseEntity
                .status(FORBIDDEN)
                .body(new ErrorMessage(
                        String.format(
                                AUTH_PROBLEM_WITH_MESSAGE,
                                exception.getMessage()
                        )
                ));
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class
    })
    public ResponseEntity<ErrorMessage> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        List<String> messageList = new ArrayList<>();

        exception.getBindingResult().getAllErrors().forEach(
                objectError -> messageList.add(objectError.getDefaultMessage())
        );

        return ResponseEntity
                .status(FORBIDDEN)
                .body(new ErrorMessage(
                                String.join(
                                        SPACE, messageList
                                ).trim()
                        )
                );
    }

}