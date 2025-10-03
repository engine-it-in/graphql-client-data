package ru.nikitinia.gqlclientdata.util;

import lombok.experimental.UtilityClass;

import java.time.OffsetDateTime;
import java.util.regex.Pattern;

@UtilityClass
public class TestConstant {

    @UtilityClass
    public class MainValue {
        public static final String TEST_STRING = "string";
        public static final int TEST_INT = 1;
        public static final Long TEST_LONG = 1L;
        public static final Long TEST_RETRY = 3L;
        public static final Long TEST_INTERVAL_RETRY = 10L;
        public static final OffsetDateTime TEST_OFFSET_DATE_TIME = OffsetDateTime.parse("2020-01-01T00:00:00Z");
        public static final Pattern PATTER_UUID =
                Pattern.compile("[a-f0-9]{8}(?:-[a-f0-9]{4}){4}[a-f0-9]{8}");
    }

}
