package com.ecommerce.produit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Informations affichées en haut de la page Swagger : http://localhost:8081/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI produitOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("produit-service API")
                .version("1.0")
                .description("Microservice de gestion du catalogue de produits et du stock (MongoDB)"));
    }
}
