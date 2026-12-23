package com.eshop.backend.dto;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Version courte pour les listes (historique) : pas de lignes, donc pas de chargement supplémentaire. */
public record CommandeResumeDto(
        Long id,
        LocalDateTime dateCommande,
        StatutCommande statut,
        BigDecimal total
) {
    public static CommandeResumeDto de(Commande c) {
        return new CommandeResumeDto(c.getId(), c.getDateCommande(), c.getStatut(), c.getTotal());
    }
}
