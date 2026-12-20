package com.eshop.backend;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderTest {

    private final PasswordEncoder encodeur = new BCryptPasswordEncoder();

    @Test
    void leMotDePasseEstHache() {
        String hache = encodeur.encode("MotDePasse123");
        assertThat(hache).isNotEqualTo("MotDePasse123");
        assertThat(hache).startsWith("$2").hasSize(60);
    }

    @Test
    void lePremierMotDePasseCorrespondAuHachage() {
        String hache = encodeur.encode("MotDePasse123");
        assertThat(encodeur.matches("MotDePasse123", hache)).isTrue();
    }

    @Test
    void unMauvaisMotDePasseEstRefuse() {
        String hache = encodeur.encode("MotDePasse123");
        assertThat(encodeur.matches("autreChose", hache)).isFalse();
    }

    @Test
    void deuxHachagesDuMemeMotDePasseSontDifferents() {
        assertThat(encodeur.encode("MotDePasse123")).isNotEqualTo(encodeur.encode("MotDePasse123"));
    }
}