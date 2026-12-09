package com.ecommerce.commande.client;

import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

/**
 * Configuration propre au client ProduitClient.
 * Volontairement SANS @Configuration : elle ne s'applique qu'au client qui la référence
 * (@FeignClient(configuration = ProduitClientConfig.class)).
 */
public class ProduitClientConfig {

    @Bean
    public ErrorDecoder produitErrorDecoder() {
        return new ProduitFeignErrorDecoder();
    }
}
