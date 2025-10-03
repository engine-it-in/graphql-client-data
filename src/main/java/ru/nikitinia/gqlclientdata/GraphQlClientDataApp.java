package ru.nikitinia.gqlclientdata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class GraphQlClientDataApp {

    public static void main(String[] args) {
        SpringApplication.run(GraphQlClientDataApp.class, args);
    }
}
