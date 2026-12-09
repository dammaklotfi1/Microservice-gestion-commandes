package com.ecommerce.produit.repository;

import com.ecommerce.produit.model.Produit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * Spring Data génère automatiquement les requêtes MongoDB à partir du nom des méthodes.
 */
public interface ProduitRepository extends MongoRepository<Produit, String> {

    List<Produit> findByCategorieIgnoreCase(String categorie);

    List<Produit> findByNomContainingIgnoreCase(String motCle);

    List<Produit> findByPrixBetween(Double min, Double max);

    List<Produit> findByQuantiteStockLessThanEqual(Integer seuil);
}
