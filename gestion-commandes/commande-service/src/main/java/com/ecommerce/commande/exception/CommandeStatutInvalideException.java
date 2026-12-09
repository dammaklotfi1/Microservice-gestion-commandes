package com.ecommerce.commande.exception;

/**
 * Exception personnalisée n°4 : opération impossible dans l'état actuel de la commande
 * (ex : annuler une commande déjà livrée) -> HTTP 409.
 */
public class CommandeStatutInvalideException extends RuntimeException {
    public CommandeStatutInvalideException(String message) {
        super(message);
    }
}
