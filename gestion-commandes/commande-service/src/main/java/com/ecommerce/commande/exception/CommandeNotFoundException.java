package com.ecommerce.commande.exception;

/**
 * Exception personnalisée n°1 : aucune commande avec l'id demandé -> HTTP 404.
 */
public class CommandeNotFoundException extends RuntimeException {
    public CommandeNotFoundException(Long id) {
        super("Commande introuvable avec l'id : " + id);
    }
}
