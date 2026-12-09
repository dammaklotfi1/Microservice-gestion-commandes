package com.ecommerce.commande.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Démonstration du Config Server : "global" vient de MyConfig/application.properties (commun à tous)
 * et "me" vient de MyConfig/commande-service.properties (spécifique à ce service).
 * @RefreshScope : après un commit dans MyConfig puis POST /actuator/refresh, les valeurs sont rechargées
 * sans redémarrer le service.
 */
@RestController
@RefreshScope
@Tag(name = "Configuration", description = "Valeurs lues depuis le Config Server")
public class InfoController {

    @Value("${me}")
    private String me;

    @Value("${global}")
    private String global;

    @GetMapping("/commandes/infos")
    @Operation(summary = "Afficher la configuration récupérée depuis le Config Server")
    public String tellMe() {
        return global + " - Je suis le microservice " + me;
    }
}
