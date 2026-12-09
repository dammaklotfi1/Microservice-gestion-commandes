package com.ecommerce.produit.dto;

import com.ecommerce.produit.model.Produit;

import java.util.List;

/**
 * Réponse combinant des données des DEUX microservices :
 * le produit (MongoDB, local) + ses commandes (MySQL, via OpenFeign vers commande-service).
 */
public class ProduitStatistiquesResponse {

    private Produit produit;
    private int nombreCommandes;
    private int quantiteTotaleVendue;
    private double chiffreAffaires;
    private List<CommandeDto> commandes;

    public ProduitStatistiquesResponse(Produit produit, List<CommandeDto> commandes) {
        this.produit = produit;
        this.commandes = commandes;
        // on ne compte que les commandes non annulées
        List<CommandeDto> valides = commandes.stream()
                .filter(c -> !"ANNULEE".equals(c.getStatut()))
                .toList();
        this.nombreCommandes = valides.size();
        this.quantiteTotaleVendue = valides.stream().mapToInt(CommandeDto::getQuantite).sum();
        this.chiffreAffaires = valides.stream().mapToDouble(CommandeDto::getMontantTotal).sum();
    }

    public Produit getProduit() { return produit; }
    public int getNombreCommandes() { return nombreCommandes; }
    public int getQuantiteTotaleVendue() { return quantiteTotaleVendue; }
    public double getChiffreAffaires() { return chiffreAffaires; }
    public List<CommandeDto> getCommandes() { return commandes; }
}
