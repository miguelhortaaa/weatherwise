package pt.ul.fc.css.weatherwise.client;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SimpleClient {

    public static void main(String[] args) {
        SpringApplication.run(SimpleClient.class, args);
    }

    @Bean
    public CommandLineRunner demo() {
        return (args) -> {
            // Test if the application works as intended
        };
    }
}