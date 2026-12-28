package com.eshop.backend.service;

import com.eshop.backend.entity.Produit;
import com.eshop.backend.repository.AdminProduitRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminProduitServiceTest {

    @Test
    void produitCommandeSeulementDesactive() {
        AdminProduitRepository repository = mock(AdminProduitRepository.class);
        Produit produit = new Produit();
        produit.setActif(true);
        when(repository.findById(1L)).thenReturn(Optional.of(produit));
        when(repository.estCommande(1L)).thenReturn(true);

        assertThat(new AdminProduitService(repository).supprimer(1L)).isFalse();
        assertThat(produit.getActif()).isFalse();
    }
}
