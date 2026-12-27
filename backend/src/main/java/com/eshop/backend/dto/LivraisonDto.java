package com.eshop.backend.dto;

import com.eshop.backend.entity.*;

import java.time.LocalDateTime;

public record LivraisonDto(Long id, Long commandeId, StatutLivraison statut, StatutCommande statutCommande,
                           AdresseDto adresse, String client, String telephone,
                           LocalDateTime dateAffectation, LocalDateTime dateExpedition, LocalDateTime dateLivraison) {

    public static LivraisonDto de(Livraison l) {
        Commande c = l.getCommande();
        return new LivraisonDto(l.getId(), c.getId(), l.getStatut(), c.getStatut(), AdresseDto.de(c.getAdresse()),
                c.getUtilisateur().getPrenom() + " " + c.getUtilisateur().getNom(), c.getUtilisateur().getTelephone(),
                l.getDateAffectation(), l.getDateExpedition(), l.getDateLivraison());
    }
}
