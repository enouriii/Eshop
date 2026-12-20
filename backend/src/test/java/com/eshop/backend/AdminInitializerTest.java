package com.eshop.backend;

import com.eshop.backend.config.AdminInitializer;
import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminInitializerTest {

    private final UtilisateurRepository repository = mock(UtilisateurRepository.class);

    private AdminInitializer initializer(String motDePasse) {
        return new AdminInitializer(repository, new BCryptPasswordEncoder(),
                "Admin@Exemple.com", motDePasse, "Admin", "Test");
    }

    @Test
    void sansMotDePasseAucunCompteNEstCree() {
        initializer("").run(null);
        verify(repository, never()).save(any());
    }

    @Test
    void unMotDePasseTropCourtEmpecheLeDemarrage() {
        assertThatThrownBy(() -> initializer("court").run(null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void lAdministrateurEstCreeAvecUnMotDePasseHache() {
        when(repository.findByEmail("admin@exemple.com")).thenReturn(Optional.empty());

        initializer("MotDePasseLong123").run(null);

        ArgumentCaptor<Utilisateur> capture = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(capture.capture());
        Utilisateur cree = capture.getValue();
        assertThat(cree.getRole()).isEqualTo(Role.ADMIN);
        assertThat(cree.getEmail()).isEqualTo("admin@exemple.com");
        assertThat(cree.getMotDePasse()).isNotEqualTo("MotDePasseLong123").startsWith("$2");
    }

    @Test
    void unAdministrateurExistantNEstPasModifie() {
        Utilisateur existant = new Utilisateur();
        existant.setRole(Role.ADMIN);
        when(repository.findByEmail("admin@exemple.com")).thenReturn(Optional.of(existant));

        initializer("MotDePasseLong123").run(null);

        verify(repository, never()).save(any());
    }
}