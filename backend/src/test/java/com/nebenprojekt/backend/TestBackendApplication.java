package com.nebenprojekt.backend;

import org.springframework.boot.SpringApplication;

/**
 * Startet die Anwendung mit eingebetteter PostgreSQL und Demo-Daten, ganz ohne
 * Docker: {@code ./mvnw spring-boot:test-run}. Die Daten gehen beim Beenden verloren.
 */
public class TestBackendApplication {

    public static void main(String[] args) {
        System.setProperty("spring.datasource.url", EmbeddedPostgres.jdbcUrl());
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "");
        SpringApplication.run(BackendApplication.class, args);
    }
}
