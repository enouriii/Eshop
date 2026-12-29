package com.eshop.backend.service;

import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.entity.Role;
import com.eshop.backend.repository.AdminUtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminUtilisateurServiceTest {

    @Test
    void creeUnLivreurAvecEmailNormalise() {
        AdminUtilisateurRepository repository = mock(AdminUtilisateurRepository.class);
        when(repository.save(any(Utilisateur.class))).thenAnswer(appel -> {
            Utilisateur u = appel.getArgument(0);
            assertThat(u.getRole()).isEqualTo(Role.LIVREUR);
            return u;
        });
        AdminUtilisateurService service = new AdminUtilisateurService(repository, mock(PasswordEncoder.class));

        var compte = service.creerLivreur("Nom", "Prenom", " Liv@Exemple.com ", "MotDePasse123!", "20000000");

        assertThat(compte.email()).isEqualTo("liv@exemple.com");
    }
}
