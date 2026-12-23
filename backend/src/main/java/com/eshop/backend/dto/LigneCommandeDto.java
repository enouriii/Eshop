package com.eshop.backend.dto;

import com.eshop.backend.entity.LigneCommande;

import java.math.BigDecimal;

public record LigneCommandeDto(
        Long id,
        Long produitId,
        String produitNom,
        Integer quantite,
        BigDecimal prixUnitaire,
        BigDecimal sousTotal
) {
    /** À appeler dans une transaction : le produit est chargé à la demande (LAZY). */
    public static LigneCommandeDto de(LigneCommande l) {
        return new LigneCommandeDto(l.getId(), l.getProduit().getId(), l.getProduit().getNom(),
                l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal());
    }
}
