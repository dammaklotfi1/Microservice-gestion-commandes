package com.ecommerce.commande.exception;

/**
 * Exception personnalisée n°2 : produit-service a répondu 404 (le produit commandé n'existe pas).
 * Levée par ProduitFeignErrorDecoder -> HTTP 404.
 */
public class ProduitIntrouvableException extends RuntimeException {
    public ProduitIntrouvableException(String message) {
        super(message);
    }
}
