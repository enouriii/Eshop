package com.eshop.backend;

import com.eshop.backend.entity.StatutCommande;
import org.junit.jupiter.api.Test;

import static com.eshop.backend.entity.StatutCommande.*;
import static org.assertj.core.api.Assertions.assertThat;

class StatutCommandeTest {

    @Test
    void uneCommandeEnAttenteSePayeOuSAnnule() {
        assertThat(EN_ATTENTE.suivantsPossibles()).containsExactlyInAnyOrder(PAYEE, ANNULEE);
    }

    @Test
    void uneCommandePayeeSExpedieOuSAnnule() {
        assertThat(PAYEE.suivantsPossibles()).containsExactlyInAnyOrder(EXPEDIEE, ANNULEE);
    }

    @Test
    void uneCommandeExpedieeNePeutQueEtreLivree() {
        assertThat(EXPEDIEE.suivantsPossibles()).containsExactly(LIVREE);
        assertThat(EXPEDIEE.estAnnulable()).isFalse();
    }

    @Test
    void livreeEtAnnuleeSontDesEtatsFinaux() {
        assertThat(LIVREE.estTerminal()).isTrue();
        assertThat(ANNULEE.estTerminal()).isTrue();
        assertThat(LIVREE.suivantsPossibles()).isEmpty();
        assertThat(ANNULEE.suivantsPossibles()).isEmpty();
    }

    @Test
    void onNePeutPasSauterUneEtapeNiResterSurPlace() {
        assertThat(EN_ATTENTE.peutPasserA(EXPEDIEE)).isFalse();
        assertThat(EN_ATTENTE.peutPasserA(LIVREE)).isFalse();
        assertThat(PAYEE.peutPasserA(PAYEE)).isFalse();
        assertThat(PAYEE.peutPasserA(EN_ATTENTE)).isFalse();
    }

    @Test
    void seulesLesCommandesNonExpedieesSontAnnulables() {
        assertThat(EN_ATTENTE.estAnnulable()).isTrue();
        assertThat(PAYEE.estAnnulable()).isTrue();
        for (StatutCommande statut : new StatutCommande[]{EXPEDIEE, LIVREE, ANNULEE}) {
            assertThat(statut.estAnnulable()).as(statut.name()).isFalse();
        }
    }
}
