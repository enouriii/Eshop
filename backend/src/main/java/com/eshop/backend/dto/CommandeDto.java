package com.eshop.backend.dto;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CommandeDto(
        Long id,
        LocalDateTime dateCommande,
        StatutCommande statut,
        BigDecimal total,
        AdresseDto adresse,
        List<LigneCommandeDto> lignes
) {
    /** À appeler dans une transaction : l'adresse et les lignes sont chargées à la demande (LAZY). */
    public static CommandeDto de(Commande c) {
        return new CommandeDto(c.getId(), c.getDateCommande(), c.getStatut(), c.getTotal(),
                AdresseDto.de(c.getAdresse()),
                c.getLignes().stream().map(LigneCommandeDto::de).toList());
    }
}
