package com.ecommerce.configservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Config Server : expose, via HTTP, les fichiers de configuration du dépôt Git MyConfig.
 * Chaque microservice (client) récupère sa configuration au démarrage depuis
 * http://localhost:8888/{spring.application.name}/default
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
