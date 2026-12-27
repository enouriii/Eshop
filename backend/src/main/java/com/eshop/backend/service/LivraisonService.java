package com.eshop.backend.service;

import com.eshop.backend.dto.AdresseDto;
import com.eshop.backend.dto.LivraisonDto;
import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LivraisonService {

    public record CommandeALivrer(Long commandeId, AdresseDto adresse) {
    }

    private final LivraisonRepository livraisonRepository;
    private final UtilisateurRepository utilisateurRepository;

    public LivraisonService(LivraisonRepository livraisonRepository, UtilisateurRepository utilisateurRepository) {
        this.livraisonRepository = livraisonRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    public List<CommandeALivrer> disponibles() {
        return livraisonRepository.commandesSansLivreur(StatutCommande.PAYEE).stream()
                .map(c -> new CommandeALivrer(c.getId(), AdresseDto.de(c.getAdresse()))).toList();
    }

    @Transactional(readOnly = true)
    public List<LivraisonDto> mesLivraisons(String email) {
        return livraisonRepository.findByLivreurEmailOrderByIdDesc(email).stream().map(LivraisonDto::de).toList();
    }

    @Transactional
    public LivraisonDto prendreEnCharge(Long commandeId, String email) {
        Commande commande = verrouiller(commandeId);
        if (commande.getStatut() != StatutCommande.PAYEE || livraisonRepository.existsByCommandeId(commandeId)) {
            throw conflit("Cette commande n'est pas disponible");
        }
        Utilisateur livreur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable"));
        return LivraisonDto.de(livraisonRepository.save(new Livraison(commande, livreur)));
    }

    @Transactional
    public LivraisonDto expedier(Long id, String email) {
        Livraison livraison = maLivraison(id, email);
        Commande commande = verrouiller(livraison.getCommande().getId());
        if (livraison.getStatut() != StatutLivraison.AFFECTEE || commande.getStatut() != StatutCommande.PAYEE) {
            throw conflit("Expédition impossible dans l'état actuel");
        }
        commande.changerStatut(StatutCommande.EXPEDIEE);
        livraison.expedier();
        return LivraisonDto.de(livraison);
    }

    @Transactional
    public LivraisonDto livrer(Long id, String email) {
        Livraison livraison = maLivraison(id, email);
        Commande commande = verrouiller(livraison.getCommande().getId());
        if (livraison.getStatut() != StatutLivraison.EXPEDIEE || commande.getStatut() != StatutCommande.EXPEDIEE) {
            throw conflit("La commande doit être expédiée avant d'être livrée");
        }
        commande.changerStatut(StatutCommande.LIVREE);
        livraison.livrer();
        return LivraisonDto.de(livraison);
    }

    // La livraison d'un autre livreur est "introuvable"
    private Livraison maLivraison(Long id, String email) {
        return livraisonRepository.findByIdAndLivreurEmail(id, email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livraison introuvable"));
    }

    private Commande verrouiller(Long commandeId) {
        return livraisonRepository.verrouillerCommande(commandeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }

    private ResponseStatusException conflit(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
