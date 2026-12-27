package com.eshop.backend.service;

import com.eshop.backend.dto.PaiementDto;
import com.eshop.backend.dto.PaiementRequest;
import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Paiement;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.entity.StatutPaiement;
import com.eshop.backend.repository.PaiementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PaiementServiceTest {

    private final PaiementRepository repository = mock(PaiementRepository.class);
    private final PaiementService service = new PaiementService(repository);
    private final Commande commande = new Commande();

    @BeforeEach
    void preparer() {
        when(repository.verrouillerCommande(1L, "c@exemple.com")).thenReturn(Optional.of(commande));
        when(repository.save(any(Paiement.class))).thenAnswer(appel -> appel.getArgument(0));
    }

    private PaiementDto payer(String numero) {
        return service.payer(1L, "c@exemple.com", new PaiementRequest(numero, "12/99", "123"));
    }

    @Test
    void carteAcceptee() {
        PaiementDto paiement = payer("4242424242424242");
        assertThat(paiement.statut()).isEqualTo(StatutPaiement.REUSSI);
        assertThat(paiement.quatreDerniers()).isEqualTo("4242");
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.PAYEE);
    }

    @Test
    void carteRefusee() {
        assertThat(payer("4000000000000002").statut()).isEqualTo(StatutPaiement.ECHOUE);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.EN_ATTENTE);
    }

    @Test
    void pasDeDoublePaiement() {
        payer("4242424242424242");
        assertThatThrownBy(() -> payer("4242424242424242")).isInstanceOf(ResponseStatusException.class);
    }
}
