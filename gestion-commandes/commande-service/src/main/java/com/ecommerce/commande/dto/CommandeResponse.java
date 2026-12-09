package com.ecommerce.commande.dto;

import com.ecommerce.commande.model.Commande;

import java.time.LocalDateTime;

/**
 * Commande "enrichie" : données de la commande (MySQL) + détails complets du produit
 * récupérés auprès de produit-service grâce à OpenFeign.
 */
public class CommandeResponse {

    private Long id;
    private String nomClient;
    private Integer quantite;
    private Double prixUnitaire;
    private Double montantTotal;
    private LocalDateTime dateCommande;
    private String statut;
    private ProduitDto produit;

    public CommandeResponse(Commande c, ProduitDto produit) {
        this.id = c.getId();
        this.nomClient = c.getNomClient();
        this.quantite = c.getQuantite();
        this.prixUnitaire = c.getPrixUnitaire();
        this.montantTotal = c.getMontantTotal();
        this.dateCommande = c.getDateCommande();
        this.statut = c.getStatut().name();
        this.produit = produit;
    }

    public Long getId() { return id; }
    public String getNomClient() { return nomClient; }
    public Integer getQuantite() { return quantite; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public Double getMontantTotal() { return montantTotal; }
    public LocalDateTime getDateCommande() { return dateCommande; }
    public String getStatut() { return statut; }
    public ProduitDto getProduit() { return produit; }
}
