package com.eshop.backend.service;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.dto.CommandeResumeDto;
import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SuiviCommandeService {

    public record PageCommandes(List<CommandeResumeDto> contenu, int page, int totalPages) {
    }

    private final CommandeRepository commandeRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;
    private final PaiementRepository paiementRepository;

    public SuiviCommandeService(CommandeRepository commandeRepository, UtilisateurRepository utilisateurRepository,
                                ProduitRepository produitRepository, PaiementRepository paiementRepository) {
        this.commandeRepository = commandeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.produitRepository = produitRepository;
        this.paiementRepository = paiementRepository;
    }

    @Transactional(readOnly = true)
    public PageCommandes lister(String email, int page) {
        Page<Commande> resultat = commandeRepository.findByUtilisateurId(idClient(email),
                PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "id")));
        return new PageCommandes(resultat.map(CommandeResumeDto::de).getContent(),
                resultat.getNumber(), resultat.getTotalPages());
    }

    @Transactional(readOnly = true)
    public CommandeDto detail(Long id, String email) {
        return commandeRepository.findByIdAndUtilisateurId(id, idClient(email))
                .map(CommandeDto::de).orElseThrow(this::introuvable);
    }

    @Transactional
    public CommandeDto annuler(Long id, String email) {
        // Même verrou que le paiement : les deux actions ne peuvent pas se croiser
        Commande commande = paiementRepository.verrouillerCommande(id, email).orElseThrow(this::introuvable);
        if (!commande.getStatut().estAnnulable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette commande ne peut plus être annulée");
        }
        List<Long> ids = commande.getLignes().stream().map(l -> l.getProduit().getId()).toList();
        Map<Long, Produit> produits = produitRepository.findAllByIdInOrderById(ids).stream()
                .collect(Collectors.toMap(Produit::getId, Function.identity()));
        for (LigneCommande ligne : commande.getLignes()) {
            Produit produit = produits.get(ligne.getProduit().getId());
            produit.setStock(produit.getStock() + ligne.getQuantite());
        }
        commande.changerStatut(StatutCommande.ANNULEE);
        return CommandeDto.de(commande);
    }

    private Long idClient(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable"))
                .getId();
    }

    private ResponseStatusException introuvable() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable");
    }
}
