package com.ecommerce.proxyservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway (Spring Cloud Gateway).
 * Point d'entrée unique : le client n'appelle que http://localhost:8083, la Gateway
 * redirige vers le bon microservice en demandant son adresse à Eureka (lb://nom-du-service).
 * Les routes sont définies dans le Config Server (MyConfig/proxy-service.properties).
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ProxyServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProxyServiceApplication.class, args);
    }
}
