package tn.essat.smartstockmcpserver.dto;

import tn.essat.smartstockmcpserver.entity.Produit;

public record ProduitDto(
        String reference,
        String designation,
        String categorie,
        double prixVente,
        int quantiteStock,
        int seuilAlerte,
        String fournisseur) {

    public static ProduitDto from(Produit p) {
        return new ProduitDto(
                p.getReference(),
                p.getDesignation(),
                p.getCategorie(),
                p.getPrixVente(),
                p.getQuantiteStock(),
                p.getSeuilAlerte(),
                p.getFournisseur() != null ? p.getFournisseur().getNom() : null);
    }
}