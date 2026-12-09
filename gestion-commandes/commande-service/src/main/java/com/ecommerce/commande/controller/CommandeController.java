package com.ecommerce.commande.controller;

import com.ecommerce.commande.dto.CommandeRequest;
import com.ecommerce.commande.dto.CommandeResponse;
import com.ecommerce.commande.model.Commande;
import com.ecommerce.commande.model.StatutCommande;
import com.ecommerce.commande.service.CommandeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/commandes")
@Tag(name = "Commandes", description = "Gestion des commandes (MySQL) - communique avec produit-service via OpenFeign")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @GetMapping
    @Operation(summary = "Lister toutes les commandes")
    public List<Commande> getAll() {
        return commandeService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher une commande (404 si introuvable)")
    public Commande getById(@PathVariable Long id) {
        return commandeService.getById(id);
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "[OpenFeign] Commande + détails complets du produit récupérés dans produit-service")
    public CommandeResponse getDetails(@PathVariable Long id) {
        return commandeService.getDetails(id);
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Commandes d'un produit (utilisé par produit-service via OpenFeign)")
    public List<Commande> getByProduit(@PathVariable String produitId) {
        return commandeService.getByProduit(produitId);
    }

    @GetMapping("/client/{nomClient}")
    @Operation(summary = "Commandes d'un client")
    public List<Commande> getByClient(@PathVariable String nomClient) {
        return commandeService.getByClient(nomClient);
    }

    @GetMapping("/statut/{statut}")
    @Operation(summary = "Commandes par statut : EN_COURS, LIVREE ou ANNULEE")
    public List<Commande> getByStatut(@PathVariable StatutCommande statut) {
        return commandeService.getByStatut(statut);
    }

    @PostMapping
    @Operation(summary = "[OpenFeign] Passer une commande : vérifie le produit et son stock puis diminue le stock")
    public ResponseEntity<CommandeResponse> passerCommande(@Valid @RequestBody CommandeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commandeService.passerCommande(request));
    }

    @PutMapping("/{id}/annuler")
    @Operation(summary = "[OpenFeign] Annuler une commande EN_COURS et remettre la quantité en stock")
    public Commande annuler(@PathVariable Long id) {
        return commandeService.annuler(id);
    }

    @PutMapping("/{id}/livrer")
    @Operation(summary = "Marquer une commande EN_COURS comme LIVREE")
    public Commande livrer(@PathVariable Long id) {
        return commandeService.livrer(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une commande (refusé si elle est EN_COURS)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
