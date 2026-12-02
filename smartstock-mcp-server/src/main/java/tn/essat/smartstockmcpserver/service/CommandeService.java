package tn.essat.smartstockmcpserver.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.essat.smartstockmcpserver.dto.CommandeDto;
import tn.essat.smartstockmcpserver.dto.ProduitDto;
import tn.essat.smartstockmcpserver.entity.*;
import tn.essat.smartstockmcpserver.exception.BusinessException;
import tn.essat.smartstockmcpserver.repository.CommandeFournisseurRepository;
import tn.essat.smartstockmcpserver.repository.MouvementRepository;
import tn.essat.smartstockmcpserver.repository.ProduitRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommandeService {

    private final CommandeFournisseurRepository commandeRepository;
    private final ProduitRepository produitRepository;
    private final MouvementRepository mouvementRepository;
    private final StockService stockService;

    /** Crée une commande fournisseur EN_ATTENTE pour un produit. */
    @Transactional
    public CommandeDto passerCommande(String reference, int quantite) {
        if (quantite <= 0) {
            throw new BusinessException("La quantité à commander doit être strictement positive.");
        }
        Produit produit = stockService.trouverParReference(reference);

        if (commandeRepository.existsByProduitIdAndStatut(produit.getId(), StatutCommande.EN_ATTENTE)) {
            throw new BusinessException(String.format(
                    "Commande refusée : une commande est déjà EN_ATTENTE pour %s (%s).",
                    produit.getReference(), produit.getDesignation()));
        }
        if (produit.getFournisseur() == null) {
            throw new BusinessException(
                    "Commande impossible : aucun fournisseur n'est associé à " + produit.getReference() + ".");
        }

        CommandeFournisseur commande = commandeRepository.save(CommandeFournisseur.builder()
                .produit(produit)
                .quantite(quantite)
                .statut(StatutCommande.EN_ATTENTE)
                .dateCommande(LocalDate.now())
                .build());

        return CommandeDto.from(commande);
    }

    /** Marque la commande RECUE, augmente le stock et crée un mouvement d'entrée. */
    @Transactional
    public ProduitDto receptionnerCommande(Long commandeId) {
        CommandeFournisseur commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new BusinessException(
                        "Aucune commande trouvée avec l'identifiant " + commandeId + "."));

        if (commande.getStatut() == StatutCommande.RECUE) {
            throw new BusinessException("La commande " + commandeId + " a déjà été réceptionnée.");
        }

        Produit produit = commande.getProduit();
        produit.setQuantiteStock(produit.getQuantiteStock() + commande.getQuantite());
        produitRepository.save(produit);

        commande.setStatut(StatutCommande.RECUE);
        commandeRepository.save(commande);

        mouvementRepository.save(Mouvement.builder()
                .produit(produit)
                .type(TypeMouvement.ENTREE)
                .quantite(commande.getQuantite())
                .date(LocalDateTime.now())
                .build());

        return ProduitDto.from(produit);
    }
}