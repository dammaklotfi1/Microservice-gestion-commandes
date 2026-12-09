package com.ecommerce.produit.controller;

import com.ecommerce.produit.dto.ProduitStatistiquesResponse;
import com.ecommerce.produit.exception.ErrorResponse;
import com.ecommerce.produit.model.Produit;
import com.ecommerce.produit.service.ProduitService;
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
@RequestMapping("/produits")
@Tag(name = "Produits", description = "Catalogue des produits et gestion du stock (MongoDB)")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    @Operation(summary = "Lister tous les produits")
    @ApiResponse(responseCode = "200", description = "Liste des produits", useReturnTypeSchema = true)
    public List<Produit> getAll() {
        return produitService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un produit par son id")
    @ApiResponse(responseCode = "200", description = "Produit trouvé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Produit getById(@PathVariable String id) {
        return produitService.getById(id);
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Lister les produits d'une catégorie")
    @ApiResponse(responseCode = "200", description = "Produits de la catégorie (liste vide si aucun)", useReturnTypeSchema = true)
    public List<Produit> getByCategorie(@PathVariable String categorie) {
        return produitService.getByCategorie(categorie);
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher des produits par mot-clé dans le nom")
    @ApiResponse(responseCode = "200", description = "Produits dont le nom contient le mot-clé", useReturnTypeSchema = true)
    public List<Produit> rechercher(@RequestParam String nom) {
        return produitService.rechercher(nom);
    }

    @GetMapping("/prix")
    @Operation(summary = "Lister les produits dont le prix est compris entre min et max")
    @ApiResponse(responseCode = "200", description = "Produits dans la tranche de prix", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "min est supérieur à max",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<Produit> getByPrix(@RequestParam Double min, @RequestParam Double max) {
        return produitService.getByPrix(min, max);
    }

    @GetMapping("/stock-faible")
    @Operation(summary = "Produits dont le stock est inférieur ou égal au seuil d'alerte (défini dans le Config Server)")
    @ApiResponse(responseCode = "200", description = "Produits en stock faible", useReturnTypeSchema = true)
    public List<Produit> getStockFaible() {
        return produitService.getStockFaible();
    }

    @GetMapping("/{id}/commandes")
    @Operation(summary = "[OpenFeign] Produit + ses commandes récupérées depuis commande-service + statistiques de vente")
    @ApiResponse(responseCode = "200", description = "Produit, commandes et statistiques", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "commande-service est indisponible (appel OpenFeign impossible)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ProduitStatistiquesResponse getStatistiques(@PathVariable String id) {
        return produitService.getStatistiques(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter un produit (l'id est généré : P011, P012...)")
    @ApiResponse(responseCode = "201", description = "Produit créé", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Données invalides (nom vide, prix négatif...) : la liste des champs en erreur est dans 'details'",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Produit> create(@Valid @RequestBody Produit produit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produitService.create(produit));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit")
    @ApiResponse(responseCode = "200", description = "Produit modifié", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Données invalides : la liste des champs en erreur est dans 'details'",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Produit update(@PathVariable String id, @Valid @RequestBody Produit produit) {
        return produitService.update(id, produit);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[OpenFeign] Supprimer un produit (refusé s'il est présent dans des commandes)")
    @ApiResponse(responseCode = "204", description = "Produit supprimé")
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "ProduitDejaCommandeException : le produit est présent dans des commandes",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "commande-service est indisponible (appel OpenFeign impossible)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(@PathVariable String id) {
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/stock/diminuer")
    @Operation(summary = "Diminuer le stock (appelé par commande-service via OpenFeign)")
    @ApiResponse(responseCode = "200", description = "Stock diminué, produit mis à jour", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "La quantité doit être strictement positive",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "StockInsuffisantException : quantité demandée supérieure au stock",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Produit diminuerStock(@PathVariable String id, @RequestParam int quantite) {
        return produitService.diminuerStock(id, quantite);
    }

    @PutMapping("/{id}/stock/augmenter")
    @Operation(summary = "Augmenter le stock (réapprovisionnement ou annulation d'une commande)")
    @ApiResponse(responseCode = "200", description = "Stock augmenté, produit mis à jour", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "La quantité doit être strictement positive",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "ProduitNotFoundException : aucun produit avec cet id",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Produit augmenterStock(@PathVariable String id, @RequestParam int quantite) {
        return produitService.augmenterStock(id, quantite);
    }
}
