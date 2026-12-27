package com.eshop.backend.service;

import com.eshop.backend.dto.AdresseDto;
import com.eshop.backend.dto.AdresseRequest;
import com.eshop.backend.entity.Adresse;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.AdresseRepository;
import com.eshop.backend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdresseService {

    private final AdresseRepository adresseRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AdresseService(AdresseRepository adresseRepository, UtilisateurRepository utilisateurRepository) {
        this.adresseRepository = adresseRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional(readOnly = true)
    public List<AdresseDto> lister(String email) {
        return adresseRepository.findByUtilisateurIdAndActifTrueOrderByIdDesc(client(email).getId())
                .stream().map(AdresseDto::de).toList();
    }

    @Transactional
    public AdresseDto creer(String email, AdresseRequest requete) {
        Adresse adresse = new Adresse();
        adresse.setRue(requete.rue().trim());
        adresse.setVille(requete.ville().trim());
        adresse.setCodePostal(requete.codePostal().trim());
        adresse.setPays(requete.pays().trim());
        adresse.setUtilisateur(client(email));
        return AdresseDto.de(adresseRepository.save(adresse));
    }

    // Modifier = archiver puis recréer : les anciennes commandes gardent leur adresse
    @Transactional
    public AdresseDto modifier(Long id, String email, AdresseRequest requete) {
        supprimer(id, email);
        return creer(email, requete);
    }

    @Transactional
    public void supprimer(Long id, String email) {
        Adresse adresse = adresseRepository.findByIdAndUtilisateurId(id, client(email).getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Adresse introuvable"));
        adresse.setActif(false);
    }

    private Utilisateur client(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable"));
    }
}
