package com.eshop.backend.service;

import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FavoriService {

    private final FavoriRepository favoriRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;

    public FavoriService(FavoriRepository favoriRepository, UtilisateurRepository utilisateurRepository,
                         ProduitRepository produitRepository) {
        this.favoriRepository = favoriRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.produitRepository = produitRepository;
    }

    @Transactional(readOnly = true)
    public List<ProduitDto> lister(String email) {
        return favoriRepository.findByUtilisateurId(client(email).getId()).stream()
                .map(Favori::getProduit)
                .filter(p -> Boolean.TRUE.equals(p.getActif()))
                .map(p -> new ProduitDto(p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getStock(),
                        p.getImageUrl(), p.getActif(), p.getCategorie().getId(), p.getCategorie().getNom()))
                .toList();
    }

    @Transactional
    public void ajouter(String email, Long produitId) {
        Utilisateur utilisateur = client(email);
        Produit produit = produitRepository.findById(produitId)
                .filter(p -> Boolean.TRUE.equals(p.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (!favoriRepository.existsById(new FavoriId(utilisateur.getId(), produitId))) {
            favoriRepository.save(new Favori(utilisateur, produit));
        }
    }

    @Transactional
    public void retirer(String email, Long produitId) {
        favoriRepository.deleteById(new FavoriId(client(email).getId(), produitId));
    }

    private Utilisateur client(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable"));
    }
}
