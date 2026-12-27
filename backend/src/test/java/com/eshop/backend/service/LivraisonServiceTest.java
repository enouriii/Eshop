package com.eshop.backend.service;

import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LivraisonServiceTest {

    @Test
    void pasDeLivraisonAvantExpedition() {
        LivraisonRepository repository = mock(LivraisonRepository.class);
        Commande commande = new Commande();
        ReflectionTestUtils.setField(commande, "id", 4L);
        commande.changerStatut(StatutCommande.PAYEE);
        Livraison livraison = new Livraison(commande, new Utilisateur());
        when(repository.findByIdAndLivreurEmail(1L, "l@exemple.com")).thenReturn(Optional.of(livraison));
        when(repository.verrouillerCommande(4L)).thenReturn(Optional.of(commande));
        LivraisonService service = new LivraisonService(repository, mock(UtilisateurRepository.class));

        assertThatThrownBy(() -> service.livrer(1L, "l@exemple.com")).isInstanceOf(ResponseStatusException.class);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.PAYEE);
        assertThat(livraison.getStatut()).isEqualTo(StatutLivraison.AFFECTEE);
    }
}
