package com.ecommerce.produit.dto;

import java.time.LocalDateTime;

/**
 * Copie simplifiée de l'entité Commande de commande-service.
 * Ce n'est PAS une entité : juste un objet qui reçoit le JSON renvoyé par OpenFeign.
 */
public class CommandeDto {

    private Long id;
    private String produitId;
    private String nomClient;
    private Integer quantite;
    private Double montantTotal;
    private LocalDateTime dateCommande;
    private String statut;

    public CommandeDto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProduitId() { return produitId; }
    public void setProduitId(String produitId) { this.produitId = produitId; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }

    public Double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(Double montantTotal) { this.montantTotal = montantTotal; }

    public LocalDateTime getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDateTime dateCommande) { this.dateCommande = dateCommande; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
