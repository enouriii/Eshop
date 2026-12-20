package com.eshop.backend.service;

import com.eshop.backend.dto.ConnexionRequest;
import com.eshop.backend.dto.ConnexionResponse;
import com.eshop.backend.dto.InscriptionRequest;
import com.eshop.backend.dto.UtilisateurDto;
import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.UtilisateurRepository;
import com.eshop.backend.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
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

    @Transactional(readOnly = true)
    public ConnexionResponse connecter(ConnexionRequest requete) {
        String email = requete.email().trim().toLowerCase(Locale.ROOT);

        Authentication authentification;
        try {
            authentification = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, requete.motDePasse()));
        } catch (AuthenticationException e) {
            // Même message pour un e-mail inconnu, un mauvais mot de passe ou un compte désactivé
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "E-mail ou mot de passe incorrect");
        }

        UserDetails details = (UserDetails) authentification.getPrincipal();
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "E-mail ou mot de passe incorrect"));

        String token = jwtService.generer(details);
        return new ConnexionResponse(token, "Bearer", jwtService.getDureeSecondes(),
                versDto(utilisateur));
    }
    @Transactional(readOnly = true)
    public UtilisateurDto profil(String email) {
        return utilisateurRepository.findByEmail(email)
                .map(this::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Compte introuvable"));
    }
    private UtilisateurDto versDto(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(),
                u.getEmail(), u.getTelephone(), u.getRole());
    }
}