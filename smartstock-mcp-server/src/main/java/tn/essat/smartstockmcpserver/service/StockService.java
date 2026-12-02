package tn.essat.smartstockmcpserver.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.essat.smartstockmcpserver.dto.ProduitDto;
import tn.essat.smartstockmcpserver.dto.ValeurStockDto;
import tn.essat.smartstockmcpserver.entity.Mouvement;
import tn.essat.smartstockmcpserver.entity.Produit;
import tn.essat.smartstockmcpserver.entity.TypeMouvement;
import tn.essat.smartstockmcpserver.exception.BusinessException;
import tn.essat.smartstockmcpserver.repository.MouvementRepository;
import tn.essat.smartstockmcpserver.repository.ProduitRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ProduitRepository produitRepository;
    private final MouvementRepository mouvementRepository;

    /** Recherche par mot-clé et/ou catégorie (les deux sont facultatifs). */
    @Transactional(readOnly = true)
    public List<ProduitDto> rechercherProduits(String motCle, String categorie) {
        String mc = motCle == null ? "" : motCle.trim();
        String cat = categorie == null ? "" : categorie.trim();
        return produitRepository.rechercher(mc, cat).stream()
                .map(ProduitDto::from)
                .toList();
    }

    /** Enregistre une sortie de stock + crée le mouvement correspondant. */
    @Transactional
    public ProduitDto enregistrerVente(String reference, int quantite) {
        if (quantite <= 0) {
            throw new BusinessException("La quantité vendue doit être strictement positive.");
        }
        Produit produit = trouverParReference(reference);

        if (quantite > produit.getQuantiteStock()) {
            throw new BusinessException(String.format(
                    "Vente refusée : stock insuffisant pour %s (%s). Quantité demandée : %d, quantité disponible : %d.",
                    produit.getReference(), produit.getDesignation(),
                    quantite, produit.getQuantiteStock()));
        }

        produit.setQuantiteStock(produit.getQuantiteStock() - quantite);
        produitRepository.save(produit);

        mouvementRepository.save(Mouvement.builder()
                .produit(produit)
                .type(TypeMouvement.SORTIE)
                .quantite(quantite)
                .date(LocalDateTime.now())
                .build());

        return ProduitDto.from(produit);
    }

    /** Produits dont le stock est inférieur ou égal au seuil d'alerte. */
    @Transactional(readOnly = true)
    public List<ProduitDto> produitsEnAlerte() {
        return produitRepository.findProduitsEnAlerte().stream()
                .map(ProduitDto::from)
                .toList();
    }

    /** Valeur totale du stock (prix de vente × quantité) et répartition par catégorie. */
    @Transactional(readOnly = true)
    public ValeurStockDto valeurStock() {
        List<Produit> produits = produitRepository.findAll();

        Map<String, Double> parCategorie = produits.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategorie() == null ? "Sans catégorie" : p.getCategorie(),
                        TreeMap::new,
                        Collectors.summingDouble(p -> p.getPrixVente() * p.getQuantiteStock())));

        parCategorie.replaceAll((categorie, valeur) -> arrondir(valeur));

        double total = arrondir(parCategorie.values().stream().mapToDouble(Double::doubleValue).sum());
        return new ValeurStockDto(total, parCategorie);
    }

    // ---------- méthodes utilitaires ----------

    Produit trouverParReference(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new BusinessException("La référence du produit est obligatoire.");
        }
        return produitRepository.findByReferenceIgnoreCase(reference.trim())
                .orElseThrow(() -> new BusinessException(
                        "Aucun produit trouvé avec la référence « " + reference.trim() + " »."));
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}