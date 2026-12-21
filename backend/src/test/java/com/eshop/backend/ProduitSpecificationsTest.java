package com.eshop.backend;

import com.eshop.backend.specification.ProduitSpecifications;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProduitSpecificationsTest {

    @Test
    void decoupeEnMotsEnMinusculesSansDoublons() {
        assertThat(ProduitSpecifications.decouperTermes("  Lampe   BUREAU lampe "))
                .containsExactly("lampe", "bureau");
    }

    @Test
    void unTexteVideOuNulDonneAucunTerme() {
        assertThat(ProduitSpecifications.decouperTermes(null)).isEmpty();
        assertThat(ProduitSpecifications.decouperTermes("")).isEmpty();
        assertThat(ProduitSpecifications.decouperTermes("    ")).isEmpty();
    }

    @Test
    void ilNYAQueCinqTermesAuMaximum() {
        assertThat(ProduitSpecifications.decouperTermes("a b c d e f g"))
                .containsExactly("a", "b", "c", "d", "e");
    }

    @Test
    void lesJokersDuLikeSontNeutralises() {
        assertThat(ProduitSpecifications.echapperLike("50%_a\\b")).isEqualTo("50\\%\\_a\\\\b");
    }
}