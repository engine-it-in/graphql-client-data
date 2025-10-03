package ru.nikitinia.gqlclientdata.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constant {

    @UtilityClass
    public class ControllerTimedMetrics {
        public static final String TIME_METRIC_NAME = "controller.processing.timer";
        public static final String TIME_METRIC_DESCRIPTION = "Time taken to process controller Api";
    }

    @UtilityClass
    public class ExceptionText {

        @UtilityClass
        public class TextMessage {
            public static final String GRAPH_QL_CLIENT_CLIENT_MESSAGE = "Ошибка клиента";
            public static final String GRAPH_QL_CLIENT_SERVER_MESSAGE = "Ошибка сервера";
            public static final String EMPTY_BODY = "Тело ошибки пустое";
        }

        @UtilityClass
        public class ExceptionFormatterText {
            public static final String GRAPH_QL_CLIENT_EXCEPTION_TEXT_WITH_CODE_MESSAGE = "Ошибка GraphQl: %s";
            public static final String HANDLE_EXCEPTION_TEXT_WITH_TYPE_STATUS_BODY = "Тип ошибки: %s. Код ошибки: %s. Сообщение: %s";
        }

        @UtilityClass
        public class AuthExceptionFormatterText {
            public static final String AUTH_PROBLEM_WITH_MESSAGE = "Ошибка аутентификации к GraphQl: %s";
        }

    }

    @UtilityClass
    public class ConnectionData {
        public static final String PATH = "/auction-data";
    }

    @UtilityClass
    public class BusinessData {

        @UtilityClass
        public class GraphQlRequestDataLevel {
            public static final String DATA_LEVEL = "getData";
        }

        @UtilityClass
        public class GraphQlRequestVariables {
            public static final String ACCESS_ID = "accessId";
            public static final String VIN = "vin";
        }

    }

    @UtilityClass
    public class RedisData {
        public static final String DATA_REDIS = "GraphQlClientData";
    }

}