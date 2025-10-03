package ru.nikitinia.gqlclientdata.model.gql;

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
class ParamDataJsonTest {

    @Autowired
    private JacksonTester<ParamData> jacksonTester;

    @Value("json/param-data.json")
    private Resource json;

    private final ParamData object =
            TestData.getTestParamData();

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