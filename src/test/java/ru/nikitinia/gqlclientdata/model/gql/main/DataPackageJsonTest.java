package ru.nikitinia.gqlclientdata.model.gql.main;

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
class DataPackageJsonTest {

    @Autowired
    private JacksonTester<DataPackage> jacksonTester;

    @Value("json/data-package.json")
    private Resource json;

    private final DataPackage object =
            TestData.getDataPackage();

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