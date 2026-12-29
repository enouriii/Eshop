package com.eshop.backend.service;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.AdminUtilisateurRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AdminUtilisateurService {

    // Jamais de mot de passe dans la réponse
    public record Compte(Long id, String nom, String prenom, String email, String telephone, Boolean actif) {
    }

    private final AdminUtilisateurRepository repository;
    private final PasswordEncoder encodeur;

    public AdminUtilisateurService(AdminUtilisateurRepository repository, PasswordEncoder encodeur) {
        this.repository = repository;
        this.encodeur = encodeur;
    }

    @Transactional(readOnly = true)
    public PageDto<Compte> lister(Role role, int page) {
        verifierPasAdmin(role);
        return PageDto.de(repository.findByRole(role, PageRequest.of(Math.max(page, 0), 10, Sort.by("nom", "id")))
                .map(this::versCompte));
    }

    @Transactional
    public Compte changerActif(Long id, boolean actif) {
        Utilisateur u = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable"));
        verifierPasAdmin(u.getRole());
        u.setActif(actif);
        return versCompte(u);
    }

    @Transactional
    public Compte creerLivreur(String nom, String prenom, String email, String motDePasse, String telephone) {
        String adresse = email.trim().toLowerCase(Locale.ROOT);
        if (repository.findByEmail(adresse).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet e-mail est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(nom.trim());
        u.setPrenom(prenom.trim());
        u.setEmail(adresse);
        u.setMotDePasse(encodeur.encode(motDePasse));
        u.setTelephone(telephone.trim());
        u.setRole(Role.LIVREUR);
        return versCompte(repository.save(u));
    }

    private void verifierPasAdmin(Role role) {
        if (role == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les administrateurs ne sont pas gérés ici");
        }
    }

    private Compte versCompte(Utilisateur u) {
        return new Compte(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getTelephone(), u.getActif());
    }
}
