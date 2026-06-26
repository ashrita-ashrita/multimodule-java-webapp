package com.example.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Entry point of the multi-module Spring Boot application.
 *
 * Because the JPA entities and repositories live in separate modules
 * (entity-module / repository-module), we explicitly point Spring Boot
 * at their packages with @EntityScan and @EnableJpaRepositories --
 * component scanning alone would not find them otherwise.
 */
@SpringBootApplication(scanBasePackages = "com.example")
@EntityScan(basePackages = "com.example.entity")
@EnableJpaRepositories(basePackages = "com.example.repository")
public class ApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
