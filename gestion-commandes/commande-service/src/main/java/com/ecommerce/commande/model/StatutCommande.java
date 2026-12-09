package com.ecommerce.commande.model;

/** Cycle de vie d'une commande : EN_COURS -> LIVREE, ou EN_COURS -> ANNULEE. */
public enum StatutCommande {
    EN_COURS,
    LIVREE,
    ANNULEE
}
