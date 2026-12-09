package com.ecommerce.produit.exception;

/**
 * Exception personnalisée n°1 : levée quand aucun produit ne correspond à l'id demandé.
 * Traduite en HTTP 404 par GlobalExceptionHandler.
 */
public class ProduitNotFoundException extends RuntimeException {
    public ProduitNotFoundException(String id) {
        super("Produit introuvable avec l'id : " + id);
    }
}
