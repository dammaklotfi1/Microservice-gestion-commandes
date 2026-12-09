package com.ecommerce.produit.exception;

/**
 * Exception personnalisée n°3 : on refuse de supprimer un produit qui apparaît dans des commandes.
 * L'information vient de commande-service (appel OpenFeign). Traduite en HTTP 409.
 */
public class ProduitDejaCommandeException extends RuntimeException {
    public ProduitDejaCommandeException(String id, int nombreCommandes) {
        super("Impossible de supprimer le produit " + id + " : il est utilisé dans "
                + nombreCommandes + " commande(s)");
    }
}
