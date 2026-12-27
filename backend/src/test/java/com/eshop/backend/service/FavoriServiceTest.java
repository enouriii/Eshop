package com.eshop.backend.service;

import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FavoriServiceTest {

    @Test
    void produitInconnuRefuse() {
        UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
        ProduitRepository produits = mock(ProduitRepository.class);
        when(utilisateurs.findByEmail("c@exemple.com")).thenReturn(Optional.of(new Utilisateur()));
        when(produits.findById(9L)).thenReturn(Optional.empty());
        FavoriService service = new FavoriService(mock(FavoriRepository.class), utilisateurs, produits);

        assertThatThrownBy(() -> service.ajouter("c@exemple.com", 9L)).isInstanceOf(ResponseStatusException.class);
    }
}
