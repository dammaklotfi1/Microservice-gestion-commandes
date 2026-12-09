package com.ecommerce.commande.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entité JPA -> table "commande" de la base MySQL commandeDB.
 * Le produit est référencé seulement par son id (produitId) : il est stocké dans un AUTRE
 * microservice (produit-service / MongoDB). Pas de clé étrangère entre deux bases différentes :
 * les détails du produit sont récupérés avec OpenFeign quand on en a besoin.
 */
@Entity
@Table(name = "commande")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String produitId;

    @Column(nullable = false)
    private String nomClient;

    @Column(nullable = false)
    private Integer quantite;

    /** Prix du produit au moment de la commande (le prix catalogue peut changer ensuite). */
    private Double prixUnitaire;

    private Double montantTotal;

    private LocalDateTime dateCommande;

    @Enumerated(EnumType.STRING)
    private StatutCommande statut;

    public Commande() {
    }

    public Commande(String produitId, String nomClient, Integer quantite, Double prixUnitaire,
                    LocalDateTime dateCommande, StatutCommande statut) {
        this.produitId = produitId;
        this.nomClient = nomClient;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = prixUnitaire * quantite;
        this.dateCommande = dateCommande;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProduitId() { return produitId; }
    public void setProduitId(String produitId) { this.produitId = produitId; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }

    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public Double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(Double montantTotal) { this.montantTotal = montantTotal; }

    public LocalDateTime getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDateTime dateCommande) { this.dateCommande = dateCommande; }

    public StatutCommande getStatut() { return statut; }
    public void setStatut(StatutCommande statut) { this.statut = statut; }
}
