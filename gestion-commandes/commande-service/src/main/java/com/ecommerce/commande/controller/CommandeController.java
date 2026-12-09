package com.ecommerce.commande.controller;

import com.ecommerce.commande.dto.CommandeRequest;
import com.ecommerce.commande.dto.CommandeResponse;
import com.ecommerce.commande.exception.ErrorResponse;
import com.ecommerce.commande.model.Commande;
import com.ecommerce.commande.model.StatutCommande;
import com.ecommerce.commande.service.CommandeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Les annotations @ApiResponse documentent dans Swagger les réponses possibles de chaque endpoint,
 * y compris les erreurs produites par les exceptions personnalisées (voir GlobalExceptionHandler).
 */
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
    @ApiResponse(responseCode = "200", description = "Liste des commandes", useReturnTypeSchema = true)
    public List<Commande> getAll() {
        return commandeService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher une commande")
    @ApiResponse(responseCode = "200", description = "Commande trouvée", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "CommandeNotFoundException : aucune commande avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Commande getById(@PathVariable Long id) {
        return commandeService.getById(id);
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "[OpenFeign] Commande + détails complets du produit récupérés dans produit-service")
    @ApiResponse(responseCode = "200", description = "Commande avec les détails du produit", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "CommandeNotFoundException (commande introuvable) ou ProduitIntrouvableException (produit supprimé)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "ServiceIndisponibleException : produit-service est arrêté (appel OpenFeign impossible)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public CommandeResponse getDetails(@PathVariable Long id) {
        return commandeService.getDetails(id);
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Commandes d'un produit (utilisé par produit-service via OpenFeign)")
    @ApiResponse(responseCode = "200", description = "Commandes du produit (liste vide si aucune)", useReturnTypeSchema = true)
    public List<Commande> getByProduit(@PathVariable String produitId) {
        return commandeService.getByProduit(produitId);
    }

    @GetMapping("/client/{nomClient}")
    @Operation(summary = "Commandes d'un client")
    @ApiResponse(responseCode = "200", description = "Commandes du client (liste vide si aucune)", useReturnTypeSchema = true)
    public List<Commande> getByClient(@PathVariable String nomClient) {
        return commandeService.getByClient(nomClient);
    }

    @GetMapping("/statut/{statut}")
    @Operation(summary = "Commandes par statut : EN_COURS, LIVREE ou ANNULEE")
    @ApiResponse(responseCode = "200", description = "Commandes ayant ce statut", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Statut inconnu (autre que EN_COURS, LIVREE, ANNULEE)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<Commande> getByStatut(@PathVariable StatutCommande statut) {
        return commandeService.getByStatut(statut);
    }

    @PostMapping
    @Operation(summary = "[OpenFeign] Passer une commande : vérifie le produit et son stock puis diminue le stock")
    @ApiResponse(responseCode = "201", description = "Commande créée, stock diminué dans produit-service", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Données invalides (quantité négative, champ vide...) : la liste des champs en erreur est dans 'details'",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "ProduitIntrouvableException : produit-service ne connaît pas ce produit",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "StockInsuffisantException : pas assez de stock pour cette quantité",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "ServiceIndisponibleException : produit-service est arrêté (appel OpenFeign impossible)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<CommandeResponse> passerCommande(@Valid @RequestBody CommandeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commandeService.passerCommande(request));
    }

    @PutMapping("/{id}/annuler")
    @Operation(summary = "[OpenFeign] Annuler une commande EN_COURS et remettre la quantité en stock")
    @ApiResponse(responseCode = "200", description = "Commande annulée, stock remis dans produit-service", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "CommandeNotFoundException : aucune commande avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "CommandeStatutInvalideException : la commande est déjà LIVREE ou ANNULEE",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "ServiceIndisponibleException : produit-service est arrêté (appel OpenFeign impossible)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Commande annuler(@PathVariable Long id) {
        return commandeService.annuler(id);
    }

    @PutMapping("/{id}/livrer")
    @Operation(summary = "Marquer une commande EN_COURS comme LIVREE")
    @ApiResponse(responseCode = "200", description = "Commande livrée", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "CommandeNotFoundException : aucune commande avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "CommandeStatutInvalideException : la commande est déjà LIVREE ou ANNULEE",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Commande livrer(@PathVariable Long id) {
        return commandeService.livrer(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une commande (refusé si elle est EN_COURS)")
    @ApiResponse(responseCode = "204", description = "Commande supprimée")
    @ApiResponse(responseCode = "404", description = "CommandeNotFoundException : aucune commande avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "CommandeStatutInvalideException : la commande est EN_COURS, il faut d'abord l'annuler",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
