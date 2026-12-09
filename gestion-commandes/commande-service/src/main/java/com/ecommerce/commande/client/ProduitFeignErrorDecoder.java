package com.ecommerce.commande.client;

import com.ecommerce.commande.exception.ProduitIntrouvableException;
import com.ecommerce.commande.exception.ServiceIndisponibleException;
import com.ecommerce.commande.exception.StockInsuffisantException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;

import java.io.InputStream;

/**
 * Appelé par OpenFeign quand produit-service répond avec un code HTTP d'erreur (>= 400).
 * On lit le message JSON renvoyé par produit-service et on lève l'exception personnalisée
 * correspondante, qui sera ensuite traitée par le GlobalExceptionHandler de commande-service.
 */
public class ProduitFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String message = lireMessage(response);
        return switch (response.status()) {
            case 404 -> new ProduitIntrouvableException(
                    message != null ? message : "Produit introuvable dans produit-service");
            case 409 -> new StockInsuffisantException(
                    message != null ? message : "Stock insuffisant");
            // 503 : renvoyé par le LoadBalancer quand aucune instance de produit-service n'est dans Eureka
            case 503 -> new ServiceIndisponibleException(
                    "produit-service est indisponible (aucune instance disponible dans Eureka)");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }

    /** Extrait le champ "message" du JSON d'erreur de produit-service (ErrorResponse). */
    private String lireMessage(Response response) {
        if (response.body() == null) {
            return null;
        }
        try (InputStream body = response.body().asInputStream()) {
            JsonNode json = mapper.readTree(body);
            return json.hasNonNull("message") ? json.get("message").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
