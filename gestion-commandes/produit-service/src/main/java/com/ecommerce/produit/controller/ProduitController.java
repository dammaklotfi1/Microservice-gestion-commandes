package com.ecommerce.produit.controller;

import com.ecommerce.produit.dto.ProduitStatistiquesResponse;
import com.ecommerce.produit.model.Produit;
import com.ecommerce.produit.service.ProduitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public List<Produit> getAll() {
        return produitService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un produit par son id (404 si introuvable)")
    public Produit getById(@PathVariable String id) {
        return produitService.getById(id);
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Lister les produits d'une catégorie")
    public List<Produit> getByCategorie(@PathVariable String categorie) {
        return produitService.getByCategorie(categorie);
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher des produits par mot-clé dans le nom")
    public List<Produit> rechercher(@RequestParam String nom) {
        return produitService.rechercher(nom);
    }

    @GetMapping("/prix")
    @Operation(summary = "Lister les produits dont le prix est compris entre min et max")
    public List<Produit> getByPrix(@RequestParam Double min, @RequestParam Double max) {
        return produitService.getByPrix(min, max);
    }

    @GetMapping("/stock-faible")
    @Operation(summary = "Produits dont le stock est inférieur ou égal au seuil d'alerte (défini dans le Config Server)")
    public List<Produit> getStockFaible() {
        return produitService.getStockFaible();
    }

    @GetMapping("/{id}/commandes")
    @Operation(summary = "[OpenFeign] Produit + ses commandes récupérées depuis commande-service + statistiques de vente")
    public ProduitStatistiquesResponse getStatistiques(@PathVariable String id) {
        return produitService.getStatistiques(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter un produit (l'id est généré : P011, P012...)")
    public ResponseEntity<Produit> create(@Valid @RequestBody Produit produit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produitService.create(produit));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit")
    public Produit update(@PathVariable String id, @Valid @RequestBody Produit produit) {
        return produitService.update(id, produit);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[OpenFeign] Supprimer un produit (refusé s'il est présent dans des commandes)")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/stock/diminuer")
    @Operation(summary = "Diminuer le stock (appelé par commande-service via OpenFeign)")
    public Produit diminuerStock(@PathVariable String id, @RequestParam int quantite) {
        return produitService.diminuerStock(id, quantite);
    }

    @PutMapping("/{id}/stock/augmenter")
    @Operation(summary = "Augmenter le stock (réapprovisionnement ou annulation d'une commande)")
    public Produit augmenterStock(@PathVariable String id, @RequestParam int quantite) {
        return produitService.augmenterStock(id, quantite);
    }
}
