package com.ecommerce.commande.exception;

/**
 * Exception personnalisée n°5 : produit-service est arrêté / injoignable (appel OpenFeign impossible) -> HTTP 503.
 */
public class ServiceIndisponibleException extends RuntimeException {
    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
