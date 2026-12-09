package com.ecommerce.commande.client;

import com.ecommerce.commande.dto.ProduitDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Client OpenFeign vers produit-service.
 * - name : nom sous lequel produit-service est enregistré dans Eureka (pas d'URL en dur)
 * - configuration : ProduitClientConfig fournit un ErrorDecoder qui transforme les erreurs HTTP
 *   de produit-service (404, 409, 503) en exceptions personnalisées de commande-service.
 * Spring génère l'implémentation de cette interface au démarrage (@EnableFeignClients).
 */
@FeignClient(name = "produit-service", configuration = ProduitClientConfig.class)
public interface ProduitClient {

    @GetMapping("/produits/{id}")
    ProduitDto getProduit(@PathVariable("id") String id);

    @PutMapping("/produits/{id}/stock/diminuer")
    ProduitDto diminuerStock(@PathVariable("id") String id, @RequestParam("quantite") int quantite);

    @PutMapping("/produits/{id}/stock/augmenter")
    ProduitDto augmenterStock(@PathVariable("id") String id, @RequestParam("quantite") int quantite);
}
