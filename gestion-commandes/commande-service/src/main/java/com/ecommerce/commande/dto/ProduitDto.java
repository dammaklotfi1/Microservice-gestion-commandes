package com.ecommerce.commande.dto;

/**
 * Correspond au JSON renvoyé par produit-service (GET /produits/{id}).
 * Ce n'est pas une entité : simple objet de transfert rempli par OpenFeign (Jackson).
 * Constructeur par défaut + getters/setters obligatoires pour la désérialisation.
 */
public class ProduitDto {

    private String id;
    private String nom;
    private String description;
    private String categorie;
    private Double prix;
    private Integer quantiteStock;

    public ProduitDto() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public Double getPrix() { return prix; }
    public void setPrix(Double prix) { this.prix = prix; }

    public Integer getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(Integer quantiteStock) { this.quantiteStock = quantiteStock; }
}
