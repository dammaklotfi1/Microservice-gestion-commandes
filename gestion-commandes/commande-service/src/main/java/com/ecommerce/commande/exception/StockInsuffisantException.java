package com.ecommerce.commande.exception;

/**
 * Exception personnalisée n°3 : quantité demandée supérieure au stock disponible -> HTTP 409.
 */
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}
