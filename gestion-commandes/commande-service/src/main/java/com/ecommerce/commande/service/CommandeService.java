package com.ecommerce.commande.service;

import com.ecommerce.commande.client.ProduitClient;
import com.ecommerce.commande.dto.CommandeRequest;
import com.ecommerce.commande.dto.CommandeResponse;
import com.ecommerce.commande.dto.ProduitDto;
import com.ecommerce.commande.exception.CommandeNotFoundException;
import com.ecommerce.commande.exception.CommandeStatutInvalideException;
import com.ecommerce.commande.exception.StockInsuffisantException;
import com.ecommerce.commande.model.Commande;
import com.ecommerce.commande.model.StatutCommande;
import com.ecommerce.commande.repository.CommandeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Couche métier de commande-service. Les scénarios OpenFeign sont :
 *  1. passerCommande : vérifie le produit + son stock, puis diminue le stock dans produit-service
 *  2. getDetails     : enrichit la commande avec les informations complètes du produit
 *  3. annuler        : remet la quantité en stock dans produit-service
 */
@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ProduitClient produitClient;

    public CommandeService(CommandeRepository commandeRepository, ProduitClient produitClient) {
        this.commandeRepository = commandeRepository;
        this.produitClient = produitClient;
    }

    public List<Commande> getAll() {
        return commandeRepository.findAll();
    }

    public Commande getById(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new CommandeNotFoundException(id));
    }

    public List<Commande> getByProduit(String produitId) {
        return commandeRepository.findByProduitId(produitId);
    }

    public List<Commande> getByClient(String nomClient) {
        return commandeRepository.findByNomClientIgnoreCase(nomClient);
    }

    public List<Commande> getByStatut(StatutCommande statut) {
        return commandeRepository.findByStatut(statut);
    }

    /** Scénario OpenFeign n°2 : commande (MySQL) + produit (MongoDB via produit-service). */
    public CommandeResponse getDetails(Long id) {
        Commande commande = getById(id);
        ProduitDto produit = produitClient.getProduit(commande.getProduitId());
        return new CommandeResponse(commande, produit);
    }

    /**
     * Scénario OpenFeign n°1 : passer une commande.
     *  a) GET produit-service /produits/{id}           -> 404 => ProduitIntrouvableException
     *  b) contrôle du stock                              -> StockInsuffisantException
     *  c) PUT produit-service /produits/{id}/stock/diminuer
     *  d) enregistrement de la commande dans MySQL (prix figé au moment de la commande)
     */
    public CommandeResponse passerCommande(CommandeRequest request) {
        ProduitDto produit = produitClient.getProduit(request.getProduitId());

        if (produit.getQuantiteStock() < request.getQuantite()) {
            throw new StockInsuffisantException("Stock insuffisant pour le produit '" + produit.getNom()
                    + "' : disponible = " + produit.getQuantiteStock() + ", demandé = " + request.getQuantite());
        }

        ProduitDto produitMisAJour = produitClient.diminuerStock(produit.getId(), request.getQuantite());

        Commande commande = new Commande(produit.getId(), request.getNomClient(), request.getQuantite(),
                produit.getPrix(), LocalDateTime.now(), StatutCommande.EN_COURS);
        commandeRepository.save(commande);
        return new CommandeResponse(commande, produitMisAJour);
    }

    /** Scénario OpenFeign n°3 : annuler une commande et remettre les articles en stock. */
    public Commande annuler(Long id) {
        Commande commande = getById(id);
        if (commande.getStatut() != StatutCommande.EN_COURS) {
            throw new CommandeStatutInvalideException("Impossible d'annuler la commande " + id
                    + " : son statut est " + commande.getStatut());
        }
        produitClient.augmenterStock(commande.getProduitId(), commande.getQuantite());
        commande.setStatut(StatutCommande.ANNULEE);
        return commandeRepository.save(commande);
    }

    public Commande livrer(Long id) {
        Commande commande = getById(id);
        if (commande.getStatut() != StatutCommande.EN_COURS) {
            throw new CommandeStatutInvalideException("Impossible de livrer la commande " + id
                    + " : son statut est " + commande.getStatut());
        }
        commande.setStatut(StatutCommande.LIVREE);
        return commandeRepository.save(commande);
    }

    public void delete(Long id) {
        Commande commande = getById(id);
        if (commande.getStatut() == StatutCommande.EN_COURS) {
            throw new CommandeStatutInvalideException("La commande " + id
                    + " est EN_COURS : annulez-la d'abord (PUT /commandes/" + id + "/annuler)");
        }
        commandeRepository.delete(commande);
    }
}
