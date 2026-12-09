package com.ecommerce.commande.config;

import com.ecommerce.commande.model.Commande;
import com.ecommerce.commande.model.StatutCommande;
import com.ecommerce.commande.repository.CommandeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Alimente la table "commande" de MySQL au premier démarrage (uniquement si elle est vide).
 * Les produitId (P001...) correspondent aux produits insérés par produit-service dans MongoDB.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CommandeRepository commandeRepository;

    public DataInitializer(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

    @Override
    public void run(String... args) {
        if (commandeRepository.count() > 0) {
            log.info("Base commandeDB déjà alimentée ({} commandes)", commandeRepository.count());
            return;
        }
        List<Commande> commandes = List.of(
                new Commande("P001", "Ahmed Ben Ali", 1, 2499.0, date(2026, 11, 3, 10, 15), StatutCommande.LIVREE),
                new Commande("P006", "Ahmed Ben Ali", 2, 59.0, date(2026, 11, 3, 10, 20), StatutCommande.LIVREE),
                new Commande("P004", "Sarra Trabelsi", 1, 1599.0, date(2026, 11, 8, 14, 0), StatutCommande.LIVREE),
                new Commande("P008", "Sarra Trabelsi", 1, 249.0, date(2026, 11, 8, 14, 5), StatutCommande.ANNULEE),
                new Commande("P002", "Mohamed Gharbi", 2, 2899.0, date(2026, 11, 15, 9, 30), StatutCommande.LIVREE),
                new Commande("P003", "Mohamed Gharbi", 2, 899.0, date(2026, 11, 15, 9, 35), StatutCommande.LIVREE),
                new Commande("P005", "Amira Jlassi", 1, 3999.0, date(2026, 11, 22, 16, 45), StatutCommande.LIVREE),
                new Commande("P007", "Youssef Masmoudi", 1, 189.0, date(2026, 11, 28, 11, 10), StatutCommande.LIVREE),
                new Commande("P006", "Youssef Masmoudi", 1, 59.0, date(2026, 11, 28, 11, 12), StatutCommande.ANNULEE),
                new Commande("P001", "Ines Chaabane", 1, 2499.0, date(2026, 12, 2, 15, 0), StatutCommande.EN_COURS),
                new Commande("P004", "Amira Jlassi", 2, 1599.0, date(2026, 12, 5, 17, 25), StatutCommande.EN_COURS),
                new Commande("P007", "Ahmed Ben Ali", 3, 189.0, date(2026, 12, 7, 8, 50), StatutCommande.EN_COURS)
        );
        commandeRepository.saveAll(commandes);
        log.info("Base commandeDB alimentée avec {} commandes", commandes.size());
    }

    private static LocalDateTime date(int annee, int mois, int jour, int heure, int minute) {
        return LocalDateTime.of(annee, mois, jour, heure, minute);
    }
}
