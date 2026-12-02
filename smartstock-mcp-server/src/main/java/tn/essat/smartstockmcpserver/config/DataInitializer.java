package tn.essat.smartstockmcpserver.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.essat.smartstockmcpserver.entity.Fournisseur;
import tn.essat.smartstockmcpserver.entity.Produit;
import tn.essat.smartstockmcpserver.repository.FournisseurRepository;
import tn.essat.smartstockmcpserver.repository.ProduitRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final FournisseurRepository fournisseurRepository;
    private final ProduitRepository produitRepository;

    @Override
    public void run(String... args) {
        if (produitRepository.count() > 0) {
            return; // données déjà chargées
        }

        // ---------- 4 fournisseurs ----------
        Fournisseur techDistrib = fournisseur("TechDistrib Tunis", "commandes@techdistrib.tn", 3);
        Fournisseur infoGros    = fournisseur("InfoGros Sfax", "contact@infogros.tn", 5);
        Fournisseur megaPc      = fournisseur("MegaPC Import", "ventes@megapc-import.tn", 7);
        Fournisseur digitalSup  = fournisseur("Digital Supply Sousse", "pro@digitalsupply.tn", 2);

        // ---------- 25 produits ----------
        // (référence, désignation, catégorie, prix TND, stock, seuil d'alerte, fournisseur)
        List<Produit> produits = List.of(
                // Claviers
                produit("CLV-101", "Clavier filaire USB", "Clavier", 25.0, 30, 8, techDistrib),
                produit("CLV-102", "Clavier sans fil", "Clavier", 55.0, 15, 5, techDistrib),
                produit("CLV-103", "Clavier mécanique gamer RGB", "Clavier", 149.0, 9, 4, megaPc),
                // Souris
                produit("SOU-201", "Souris filaire optique", "Souris", 15.0, 40, 10, techDistrib),
                produit("SOU-202", "Souris sans fil 2.4 GHz", "Souris", 29.0, 24, 8, techDistrib),
                produit("SOU-203", "Souris sans fil ergonomique", "Souris", 69.0, 2, 5, megaPc),
                produit("SOU-204", "Souris gamer 12000 DPI", "Souris", 89.0, 11, 4, megaPc),
                // Stockage
                produit("DSK-301", "SSD 500 Go SATA", "Stockage", 129.0, 18, 6, infoGros),
                produit("DSK-302", "SSD 1 To NVMe", "Stockage", 239.0, 0, 3, infoGros),
                produit("DSK-303", "Disque dur externe 1 To", "Stockage", 189.0, 12, 4, infoGros),
                produit("DSK-304", "Clé USB 64 Go", "Stockage", 19.0, 50, 15, digitalSup),
                // Mémoire
                produit("RAM-401", "Barrette RAM DDR4 8 Go", "Mémoire", 95.0, 14, 5, infoGros),
                produit("RAM-402", "Barrette RAM DDR4 16 Go", "Mémoire", 170.0, 10, 4, infoGros),
                // Réseau
                produit("RES-501", "Routeur Wi-Fi 6 AX1800", "Réseau", 199.0, 8, 3, digitalSup),
                produit("RES-502", "Switch 8 ports Gigabit", "Réseau", 79.0, 4, 4, digitalSup),
                produit("RES-503", "Câble RJ45 Cat6 5 m", "Réseau", 9.0, 60, 20, digitalSup),
                produit("RES-504", "Adaptateur Wi-Fi USB", "Réseau", 35.0, 16, 5, digitalSup),
                // Écrans
                produit("ECR-601", "Écran 24 pouces Full HD", "Écran", 459.0, 7, 3, megaPc),
                produit("ECR-602", "Écran 27 pouces QHD", "Écran", 749.0, 5, 2, megaPc),
                // Accessoires
                produit("ACC-701", "Casque audio USB avec micro", "Accessoire", 59.0, 13, 5, techDistrib),
                produit("ACC-702", "Webcam HD 1080p", "Accessoire", 75.0, 1, 4, techDistrib),
                produit("ACC-703", "Hub USB-C 7 en 1", "Accessoire", 99.0, 9, 4, digitalSup),
                produit("ACC-704", "Sac à dos PC portable 15,6 pouces", "Accessoire", 65.0, 20, 6, infoGros),
                produit("ACC-705", "Tapis de souris large", "Accessoire", 22.0, 25, 8, techDistrib),
                // Impression
                produit("IMP-801", "Cartouche d'encre noire", "Impression", 45.0, 3, 6, infoGros)
        );

        produitRepository.saveAll(produits);
    }

    private Fournisseur fournisseur(String nom, String email, int delai) {
        return fournisseurRepository.save(Fournisseur.builder()
                .nom(nom)
                .email(email)
                .delaiLivraisonJours(delai)
                .build());
    }

    private Produit produit(String reference, String designation, String categorie,
                            double prix, int stock, int seuil, Fournisseur fournisseur) {
        return Produit.builder()
                .reference(reference)
                .designation(designation)
                .categorie(categorie)
                .prixVente(prix)
                .quantiteStock(stock)
                .seuilAlerte(seuil)
                .fournisseur(fournisseur)
                .build();
    }
}