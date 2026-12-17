package com.xoarena;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the XO Arena Spring Boot application.
 * Bootstraps the embedded Tomcat server, Spring Data JPA (H2), REST controllers,
 * and serves the static HTML/CSS/JS frontend from src/main/resources/static.
 */
@SpringBootApplication
public class XoArenaApplication {

    public static void main(String[] args) {
        SpringApplication.run(XoArenaApplication.class, args);
    }
}
