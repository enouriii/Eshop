package com.eshop.backend.dto;

import com.eshop.backend.entity.Paiement;
import com.eshop.backend.entity.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementDto(Long id, BigDecimal montant, LocalDateTime date, StatutPaiement statut, String quatreDerniers) {

    public static PaiementDto de(Paiement p) {
        return new PaiementDto(p.getId(), p.getMontant(), p.getDatePaiement(), p.getStatut(), p.getQuatreDerniers());
    }
}
