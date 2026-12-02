package tn.essat.smartstockmcpserver.dto;

import tn.essat.smartstockmcpserver.entity.CommandeFournisseur;

import java.time.LocalDate;

public record CommandeDto(
        Long id,
        String reference,
        String designation,
        int quantite,
        String statut,
        LocalDate dateCommande,
        String fournisseur,
        int delaiLivraisonJours) {

    public static CommandeDto from(CommandeFournisseur c) {
        var produit = c.getProduit();
        var fournisseur = produit.getFournisseur();
        return new CommandeDto(
                c.getId(),
                produit.getReference(),
                produit.getDesignation(),
                c.getQuantite(),
                c.getStatut().name(),
                c.getDateCommande(),
                fournisseur != null ? fournisseur.getNom() : null,
                fournisseur != null ? fournisseur.getDelaiLivraisonJours() : 0);
    }
}