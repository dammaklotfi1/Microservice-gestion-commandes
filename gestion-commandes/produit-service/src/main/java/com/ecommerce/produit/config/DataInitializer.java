package com.ecommerce.produit.config;

import com.ecommerce.produit.model.Produit;
import com.ecommerce.produit.repository.ProduitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Alimente la base MongoDB au premier démarrage (uniquement si la collection est vide).
 * Les ids P001..P010 sont fixes car commande-service y fait référence dans ses commandes de démo.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ProduitRepository produitRepository;

    public DataInitializer(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public void run(String... args) {
        if (produitRepository.count() > 0) {
            log.info("Base produitDB déjà alimentée ({} produits)", produitRepository.count());
            return;
        }
        List<Produit> produits = List.of(
                new Produit("P001", "Ordinateur portable Dell Inspiron 15", "Intel Core i5, 16 Go RAM, SSD 512 Go", "Informatique", 2499.0, 25),
                new Produit("P002", "Ordinateur portable HP ProBook 450", "Intel Core i7, 16 Go RAM, SSD 1 To", "Informatique", 2899.0, 15),
                new Produit("P003", "Écran Samsung 27 pouces", "Full HD, IPS, 75 Hz", "Informatique", 899.0, 40),
                new Produit("P004", "Smartphone Samsung Galaxy A55", "128 Go, écran 6.6 pouces", "Téléphonie", 1599.0, 30),
                new Produit("P005", "iPhone 15", "128 Go, noir", "Téléphonie", 3999.0, 8),
                new Produit("P006", "Souris sans fil Logitech M185", "Récepteur USB, autonomie 12 mois", "Accessoires", 59.0, 150),
                new Produit("P007", "Clavier mécanique Redragon K552", "Rétroéclairé, switches rouges", "Accessoires", 189.0, 60),
                new Produit("P008", "Casque Bluetooth JBL Tune 510BT", "Autonomie 40 h", "Accessoires", 249.0, 5),
                new Produit("P009", "Imprimante Epson EcoTank L3250", "Multifonction Wi-Fi à réservoirs", "Informatique", 749.0, 12),
                new Produit("P010", "Disque SSD Kingston 1 To", "NVMe PCIe 4.0", "Informatique", 329.0, 0)
        );
        produitRepository.saveAll(produits);
        log.info("Base produitDB alimentée avec {} produits", produits.size());
    }
}
