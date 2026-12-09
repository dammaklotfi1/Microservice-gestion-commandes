package com.ecommerce.commande.repository;

import com.ecommerce.commande.model.Commande;
import com.ecommerce.commande.model.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByProduitId(String produitId);

    List<Commande> findByNomClientIgnoreCase(String nomClient);

    List<Commande> findByStatut(StatutCommande statut);
}
