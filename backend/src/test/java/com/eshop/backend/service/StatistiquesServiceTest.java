package com.eshop.backend.service;

import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.repository.StatistiquesRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatistiquesServiceTest {

    @Test
    void tousLesStatutsSontPresentsMemeAZero() {
        StatistiquesRepository repository = mock(StatistiquesRepository.class);
        when(repository.commandesParStatut()).thenReturn(List.of());

        var resultat = new StatistiquesService(repository).parStatut();

        assertThat(resultat).containsOnlyKeys(StatutCommande.values()).containsValue(0L);
    }
}
