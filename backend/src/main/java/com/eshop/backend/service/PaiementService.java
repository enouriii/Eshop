package com.eshop.backend.service;

import com.eshop.backend.dto.PaiementDto;
import com.eshop.backend.dto.PaiementRequest;
import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Paiement;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.entity.StatutPaiement;
import com.eshop.backend.repository.PaiementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;

@Service
public class PaiementService {

    static final String CARTE_REFUSEE = "4000000000000002";

    private final PaiementRepository paiementRepository;

    public PaiementService(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @Transactional
    public PaiementDto payer(Long commandeId, String email, PaiementRequest requete) {
        Commande commande = paiementRepository.verrouillerCommande(commandeId, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette commande ne peut plus être payée");
        }
        String[] date = requete.expiration().split("/");
        YearMonth expiration = YearMonth.of(2000 + Integer.parseInt(date[1]), Integer.parseInt(date[0]));
        if (expiration.isBefore(YearMonth.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carte expirée");
        }

        boolean refusee = CARTE_REFUSEE.equals(requete.numeroCarte());
        Paiement paiement = paiementRepository.save(new Paiement(commande, commande.getTotal(),
                refusee ? StatutPaiement.ECHOUE : StatutPaiement.REUSSI,
                requete.numeroCarte().substring(12)));
        if (!refusee) {
            commande.changerStatut(StatutCommande.PAYEE);
        }
        return PaiementDto.de(paiement);
    }
}
