package com.ecommerce.produit.service;

import com.ecommerce.produit.client.CommandeClient;
import com.ecommerce.produit.dto.CommandeDto;
import com.ecommerce.produit.dto.ProduitStatistiquesResponse;
import com.ecommerce.produit.exception.ProduitDejaCommandeException;
import com.ecommerce.produit.exception.ProduitNotFoundException;
import com.ecommerce.produit.exception.StockInsuffisantException;
import com.ecommerce.produit.model.Produit;
import com.ecommerce.produit.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Couche métier du microservice produit : règles de gestion + appels OpenFeign.
 */
@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CommandeClient commandeClient;

    /** Valeur lue depuis le Config Server (MyConfig/produit-service.properties). */
    @Value("${produit.stock.seuil-alerte:10}")
    private int seuilAlerte;

    public ProduitService(ProduitRepository produitRepository, CommandeClient commandeClient) {
        this.produitRepository = produitRepository;
        this.commandeClient = commandeClient;
    }

    public List<Produit> getAll() {
        return produitRepository.findAll();
    }

    public Produit getById(String id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));
    }

    public List<Produit> getByCategorie(String categorie) {
        return produitRepository.findByCategorieIgnoreCase(categorie);
    }

    public List<Produit> rechercher(String motCle) {
        return produitRepository.findByNomContainingIgnoreCase(motCle);
    }

    public List<Produit> getByPrix(Double min, Double max) {
        if (min > max) {
            throw new IllegalArgumentException("Le prix minimum doit être inférieur au prix maximum");
        }
        return produitRepository.findByPrixBetween(min, max);
    }

    public List<Produit> getStockFaible() {
        return produitRepository.findByQuantiteStockLessThanEqual(seuilAlerte);
    }

    public Produit create(Produit produit) {
        produit.setId(genererId());
        produit.setDateCreation(LocalDateTime.now());
        return produitRepository.save(produit);
    }

    public Produit update(String id, Produit nouveau) {
        Produit existant = getById(id);
        existant.setNom(nouveau.getNom());
        existant.setDescription(nouveau.getDescription());
        existant.setCategorie(nouveau.getCategorie());
        existant.setPrix(nouveau.getPrix());
        existant.setQuantiteStock(nouveau.getQuantiteStock());
        return produitRepository.save(existant);
    }

    /**
     * Supprime un produit seulement s'il n'a jamais été commandé.
     * OpenFeign : on demande à commande-service la liste des commandes du produit.
     */
    public void delete(String id) {
        Produit produit = getById(id);
        List<CommandeDto> commandes = commandeClient.getCommandesParProduit(id);
        if (!commandes.isEmpty()) {
            throw new ProduitDejaCommandeException(id, commandes.size());
        }
        produitRepository.delete(produit);
    }

    /** Appelé par commande-service (OpenFeign) lors de la création d'une commande. */
    public Produit diminuerStock(String id, int quantite) {
        verifierQuantite(quantite);
        Produit produit = getById(id);
        if (produit.getQuantiteStock() < quantite) {
            throw new StockInsuffisantException(produit.getNom(), produit.getQuantiteStock(), quantite);
        }
        produit.setQuantiteStock(produit.getQuantiteStock() - quantite);
        return produitRepository.save(produit);
    }

    /** Appelé par commande-service (OpenFeign) lors de l'annulation d'une commande, ou pour réapprovisionner. */
    public Produit augmenterStock(String id, int quantite) {
        verifierQuantite(quantite);
        Produit produit = getById(id);
        produit.setQuantiteStock(produit.getQuantiteStock() + quantite);
        return produitRepository.save(produit);
    }

    /** OpenFeign : combine le produit (MongoDB) et ses commandes (commande-service / MySQL). */
    public ProduitStatistiquesResponse getStatistiques(String id) {
        Produit produit = getById(id);
        List<CommandeDto> commandes = commandeClient.getCommandesParProduit(id);
        return new ProduitStatistiquesResponse(produit, commandes);
    }

    private void verifierQuantite(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive");
        }
    }

    /** Génère un identifiant lisible : P001, P002, ... */
    private String genererId() {
        int max = produitRepository.findAll().stream()
                .map(Produit::getId)
                .filter(i -> i != null && i.matches("P\\d+"))
                .mapToInt(i -> Integer.parseInt(i.substring(1)))
                .max()
                .orElse(0);
        return String.format("P%03d", max + 1);
    }
}
