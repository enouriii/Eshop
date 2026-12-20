package com.eshop.backend.service;

import com.eshop.backend.dto.InscriptionRequest;
import com.eshop.backend.dto.UtilisateurDto;
import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UtilisateurDto inscrire(InscriptionRequest requete) {
        String email = requete.email().trim().toLowerCase(Locale.ROOT);

        if (utilisateurRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Un compte existe déjà avec cet e-mail");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(requete.nom().trim());
        utilisateur.setPrenom(requete.prenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(passwordEncoder.encode(requete.motDePasse()));
        utilisateur.setTelephone(requete.telephone());
        utilisateur.setRole(Role.CLIENT);

        return versDto(utilisateurRepository.save(utilisateur));
    }

    private UtilisateurDto versDto(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(),
                u.getEmail(), u.getTelephone(), u.getRole());
    }
}