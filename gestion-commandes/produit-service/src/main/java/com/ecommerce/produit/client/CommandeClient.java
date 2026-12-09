package com.ecommerce.produit.client;

import com.ecommerce.produit.dto.CommandeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Client OpenFeign vers commande-service.
 * name = nom du service dans Eureka : aucune URL "en dur", Feign demande l'adresse à Eureka
 * (via Spring Cloud LoadBalancer) puis génère l'appel HTTP à partir de cette interface.
 */
@FeignClient(name = "commande-service")
public interface CommandeClient {

    @GetMapping("/commandes/produit/{produitId}")
    List<CommandeDto> getCommandesParProduit(@PathVariable("produitId") String produitId);
}
