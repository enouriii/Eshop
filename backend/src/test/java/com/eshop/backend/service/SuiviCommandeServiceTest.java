package com.eshop.backend.service;

import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SuiviCommandeServiceTest {

    @Test
    void annulationRemetLeStockUneSeuleFois() {
        ProduitRepository produits = mock(ProduitRepository.class);
        PaiementRepository paiements = mock(PaiementRepository.class);
        SuiviCommandeService service = new SuiviCommandeService(mock(CommandeRepository.class),
                mock(UtilisateurRepository.class), produits, paiements);

        Produit produit = new Produit();
        ReflectionTestUtils.setField(produit, "id", 5L);
        produit.setNom("Lampe");
        produit.setStock(3);
        LigneCommande ligne = new LigneCommande();
        ligne.setProduit(produit);
        ligne.setQuantite(2);
        ligne.setPrixUnitaire(BigDecimal.TEN);
        Commande commande = new Commande();
        commande.setAdresse(new Adresse());
        commande.ajouterLigne(ligne);

        when(paiements.verrouillerCommande(1L, "c@exemple.com")).thenReturn(Optional.of(commande));
        when(produits.findAllByIdInOrderById(List.of(5L))).thenReturn(List.of(produit));

        service.annuler(1L, "c@exemple.com");

        assertThat(produit.getStock()).isEqualTo(5);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.ANNULEE);
        assertThatThrownBy(() -> service.annuler(1L, "c@exemple.com")).isInstanceOf(ResponseStatusException.class);
        assertThat(produit.getStock()).isEqualTo(5);
    }
}
