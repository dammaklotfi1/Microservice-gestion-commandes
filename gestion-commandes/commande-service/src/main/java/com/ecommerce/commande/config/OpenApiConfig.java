package com.ecommerce.commande.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Informations affichées en haut de la page Swagger : http://localhost:8082/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI commandeOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("commande-service API")
                .version("1.0")
                .description("Microservice de gestion des commandes (MySQL), client OpenFeign de produit-service"));
    }
}
