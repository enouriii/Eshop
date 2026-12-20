package com.eshop.backend.config;

import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private static final int LONGUEUR_MINIMALE = 12;

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String motDePasse;
    private final String nom;
    private final String prenom;

    public AdminInitializer(UtilisateurRepository utilisateurRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password:}") String motDePasse,
                            @Value("${app.admin.nom:Administrateur}") String nom,
                            @Value("${app.admin.prenom:eShop}") String prenom) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (motDePasse == null || motDePasse.isBlank()) {
            log.info("ADMIN_PASSWORD non défini : aucun compte administrateur créé au démarrage");
            return;
        }
        if (motDePasse.length() < LONGUEUR_MINIMALE) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD doit contenir au moins " + LONGUEUR_MINIMALE + " caractères");
        }

        String emailNormalise = email.trim().toLowerCase(Locale.ROOT);
        Optional<Utilisateur> existant = utilisateurRepository.findByEmail(emailNormalise);

        if (existant.isPresent()) {
            if (existant.get().getRole() == Role.ADMIN) {
                log.info("Compte administrateur déjà présent : {}", emailNormalise);
            } else {
                log.warn("Le compte {} existe mais n'est pas administrateur : aucune modification",
                        emailNormalise);
            }
            return;
        }

        Utilisateur admin = new Utilisateur();
        admin.setNom(nom);
        admin.setPrenom(prenom);
        admin.setEmail(emailNormalise);
        admin.setMotDePasse(passwordEncoder.encode(motDePasse));
        admin.setRole(Role.ADMIN);
        utilisateurRepository.save(admin);
        log.info("Compte administrateur créé : {}", emailNormalise);
    }
}