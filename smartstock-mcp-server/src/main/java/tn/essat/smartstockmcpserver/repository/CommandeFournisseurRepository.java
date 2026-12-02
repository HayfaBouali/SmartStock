package tn.essat.smartstockmcpserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstockmcpserver.entity.CommandeFournisseur;
import tn.essat.smartstockmcpserver.entity.StatutCommande;

import java.util.List;

public interface CommandeFournisseurRepository extends JpaRepository<CommandeFournisseur, Long> {

    // Règle métier : pas de seconde commande EN_ATTENTE pour le même produit
    boolean existsByProduitIdAndStatut(Long produitId, StatutCommande statut);

    List<CommandeFournisseur> findByStatut(StatutCommande statut);
}