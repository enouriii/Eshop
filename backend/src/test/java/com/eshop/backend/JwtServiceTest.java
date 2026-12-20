package com.eshop.backend;

import com.eshop.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    private static final String AUTRE_SECRET = Base64.getEncoder()
            .encodeToString("fedcba9876543210fedcba9876543210".getBytes(StandardCharsets.UTF_8));

    private final UserDetails client = User.withUsername("client@exemple.com")
            .password("inutile").roles("CLIENT").build();

    @Test
    void unJetonGenereEstRelisibleAvecLeBonEmailEtLeBonRole() {
        JwtService service = new JwtService(SECRET, 60);
        String token = service.generer(client);

        assertThat(service.extraireEmail(token)).contains("client@exemple.com");
        assertThat(service.lire(token).get().get("role", String.class)).isEqualTo("CLIENT");
    }

    @Test
    void unJetonModifieEstRefuse() {
        JwtService service = new JwtService(SECRET, 60);
        String token = service.generer(client);
        String falsifie = token.substring(0, token.length() - 4) + "AAAA";

        assertThat(service.lire(falsifie)).isEmpty();
    }

    @Test
    void unJetonSigneAvecUneAutreCleEstRefuse() {
        String token = new JwtService(AUTRE_SECRET, 60).generer(client);

        assertThat(new JwtService(SECRET, 60).lire(token)).isEmpty();
    }

    @Test
    void unJetonExpireEstRefuse() {
        JwtService service = new JwtService(SECRET, -1);
        String token = service.generer(client);

        assertThat(service.lire(token)).isEmpty();
    }

    @Test
    void unTexteQuelconqueEstRefuse() {
        assertThat(new JwtService(SECRET, 60).lire("pas-un-jeton")).isEmpty();
    }
}