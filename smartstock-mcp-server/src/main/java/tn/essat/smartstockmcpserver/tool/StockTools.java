package tn.essat.smartstockmcpserver.tool;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import tn.essat.smartstockmcpserver.dto.CommandeDto;
import tn.essat.smartstockmcpserver.dto.ProduitDto;
import tn.essat.smartstockmcpserver.dto.ValeurStockDto;
import tn.essat.smartstockmcpserver.exception.BusinessException;
import tn.essat.smartstockmcpserver.service.CommandeService;
import tn.essat.smartstockmcpserver.service.StockService;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class StockTools {

    private final StockService stockService;
    private final CommandeService commandeService;

    @McpTool(name = "rechercherProduits",
            description = "Recherche des produits du magasin par mot-clé (désignation ou référence) "
                    + "et/ou par catégorie. Renvoie pour chaque produit la quantité en stock, "
                    + "le prix de vente et le fournisseur. Sans critère, liste tous les produits.")
    public String rechercherProduits(
            @McpToolParam(description = "Mot-clé à chercher dans la désignation ou la référence "
                    + "(ex. « souris sans fil », « CLV-102 »)", required = false) String motCle,
            @McpToolParam(description = "Catégorie du produit (ex. Clavier, Souris, Stockage, Mémoire, "
                    + "Réseau, Écran, Accessoire, Impression)", required = false) String categorie) {

        List<ProduitDto> produits = stockService.rechercherProduits(motCle, categorie);
        if (produits.isEmpty()) {
            return "Aucun produit ne correspond à cette recherche.";
        }
        return produits.size() + " produit(s) trouvé(s) :\n" + formaterProduits(produits);
    }

    @McpTool(name = "enregistrerVente",
            description = "Enregistre la vente d'un produit : diminue le stock de la quantité vendue "
                    + "et crée un mouvement de sortie. La vente est refusée si la quantité demandée "
                    + "dépasse le stock disponible.")
    public String enregistrerVente(
            @McpToolParam(description = "Référence exacte du produit vendu (ex. CLV-102)", required = true) String reference,
            @McpToolParam(description = "Quantité vendue, entier strictement positif", required = true) int quantite) {

        try {
            ProduitDto p = stockService.enregistrerVente(reference, quantite);
            String message = String.format(
                    "Vente enregistrée : %d × %s (%s). Nouveau stock : %d.",
                    quantite, p.designation(), p.reference(), p.quantiteStock());
            if (p.quantiteStock() <= p.seuilAlerte()) {
                message += String.format(" Attention : le stock est maintenant sous le seuil d'alerte (%d).",
                        p.seuilAlerte());
            }
            return message;
        } catch (BusinessException e) {
            return erreur(e);
        }
    }

    @McpTool(name = "produitsEnAlerte",
            description = "Liste les produits dont le stock est inférieur ou égal au seuil d'alerte "
                    + "(y compris les produits en rupture, stock à 0).")
    public String produitsEnAlerte() {
        List<ProduitDto> produits = stockService.produitsEnAlerte();
        if (produits.isEmpty()) {
            return "Aucun produit n'est en alerte de stock.";
        }
        return produits.size() + " produit(s) en alerte :\n" + formaterProduits(produits);
    }

    @McpTool(name = "passerCommande",
            description = "Crée une commande fournisseur (statut EN_ATTENTE) pour un produit, auprès de son "
                    + "fournisseur habituel. Refusée s'il existe déjà une commande EN_ATTENTE pour ce produit.")
    public String passerCommande(
            @McpToolParam(description = "Référence exacte du produit à commander (ex. DSK-302)", required = true) String reference,
            @McpToolParam(description = "Quantité à commander, entier strictement positif", required = true) int quantite) {

        try {
            CommandeDto c = commandeService.passerCommande(reference, quantite);
            return String.format(
                    "Commande n°%d créée : %d × %s (%s) auprès de %s, livraison estimée sous %d jour(s). Statut : %s.",
                    c.id(), c.quantite(), c.designation(), c.reference(),
                    c.fournisseur(), c.delaiLivraisonJours(), c.statut());
        } catch (BusinessException e) {
            return erreur(e);
        }
    }

    @McpTool(name = "receptionnerCommande",
            description = "Marque une commande fournisseur comme RECUE, augmente le stock du produit de la "
                    + "quantité commandée et crée un mouvement d'entrée.")
    public String receptionnerCommande(
            @McpToolParam(description = "Identifiant numérique de la commande à réceptionner", required = true) Long commandeId) {

        try {
            ProduitDto p = commandeService.receptionnerCommande(commandeId);
            return String.format(
                    "Commande n°%d réceptionnée. Nouveau stock de %s (%s) : %d.",
                    commandeId, p.designation(), p.reference(), p.quantiteStock());
        } catch (BusinessException e) {
            return erreur(e);
        }
    }

    @McpTool(name = "valeurStock",
            description = "Calcule la valeur totale du stock (prix de vente × quantité, en dinars tunisiens) "
                    + "et sa répartition par catégorie.")
    public String valeurStock() {
        ValeurStockDto v = stockService.valeurStock();
        String repartition = v.valeurParCategorie().entrySet().stream()
                .map(e -> String.format(Locale.FRANCE, "- %s : %,.2f TND", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
        return String.format(Locale.FRANCE, "Valeur totale du stock : %,.2f TND.%nRépartition par catégorie :%n%s",
                v.valeurTotale(), repartition);
    }

    // ---------- mise en forme ----------

    private String formaterProduits(List<ProduitDto> produits) {
        return produits.stream()
                .map(p -> String.format(Locale.FRANCE,
                        "- %s | %s | catégorie : %s | prix : %.2f TND | stock : %d (seuil d'alerte : %d) | fournisseur : %s",
                        p.reference(), p.designation(), p.categorie(), p.prixVente(),
                        p.quantiteStock(), p.seuilAlerte(), p.fournisseur()))
                .collect(Collectors.joining("\n"));
    }

    private String erreur(BusinessException e) {
        return "ERREUR : " + e.getMessage();
    }
}