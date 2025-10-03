package ru.nikitinia.gqlclientdata.model.request;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.core.io.Resource;
import ru.nikitinia.gqlclientdata.util.TestData;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RequestJsonTest {

    @Autowired
    private JacksonTester<Request> jacksonTester;

    @Value("json/request.json")
    private Resource json;

    private final Request object =
            TestData.getTestRequest();

    @Test
    void shouldSerializeObjectToJson() throws IOException {
        assertThat(jacksonTester.write(object))
                .isStrictlyEqualToJson(json);
    }

    @Test
    void shouldDeserializeJsonToObject() throws IOException {
        assertThat(jacksonTester.read(json))
                .usingRecursiveComparison()
                .isEqualTo(object);
    }

}