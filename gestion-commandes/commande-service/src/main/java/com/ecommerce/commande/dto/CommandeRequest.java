package com.ecommerce.commande.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Données envoyées par le client pour passer une commande.
 * Le prix, le montant, la date et le statut sont calculés par le serveur.
 */
public class CommandeRequest {

    @NotBlank(message = "L'id du produit est obligatoire")
    private String produitId;

    @NotBlank(message = "Le nom du client est obligatoire")
    private String nomClient;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être strictement positive")
    private Integer quantite;

    public CommandeRequest() {
    }

    public String getProduitId() { return produitId; }
    public void setProduitId(String produitId) { this.produitId = produitId; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
}
