package com.eshop.backend.service;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.repository.AdminCommandeRepository;
import com.eshop.backend.repository.ProduitRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminCommandeServiceTest {

    @Test
    void pasExpeditionSansLivreur() {
        AdminCommandeRepository repository = mock(AdminCommandeRepository.class);
        Commande commande = new Commande();
        commande.changerStatut(StatutCommande.PAYEE);
        when(repository.verrouiller(1L)).thenReturn(Optional.of(commande));
        AdminCommandeService service = new AdminCommandeService(repository, mock(ProduitRepository.class));

        assertThatThrownBy(() -> service.changerStatut(1L, StatutCommande.EXPEDIEE))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.PAYEE);
    }
}
