package com.ecommerce.produit.exception;

/**
 * Exception personnalisée n°2 : levée quand on veut retirer du stock plus que la quantité disponible.
 * Traduite en HTTP 409 (Conflict) par GlobalExceptionHandler.
 */
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String nomProduit, int disponible, int demande) {
        super("Stock insuffisant pour le produit '" + nomProduit + "' : disponible = "
                + disponible + ", demandé = " + demande);
    }
}
