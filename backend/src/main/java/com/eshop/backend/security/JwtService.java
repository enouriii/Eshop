package com.eshop.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private static final String EMETTEUR = "eshop";

    private final SecretKey cle;
    private final long dureeSecondes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:60}") long dureeMinutes) {
        this.cle = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret.trim()));
        this.dureeSecondes = dureeMinutes * 60;
    }

    public String generer(UserDetails utilisateur) {
        Instant maintenant = Instant.now();
        String role = utilisateur.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_CLIENT")
                .replace("ROLE_", "");

        return Jwts.builder()
                .issuer(EMETTEUR)
                .subject(utilisateur.getUsername())
                .claim("role", role)
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plusSeconds(dureeSecondes)))
                .signWith(cle)
                .compact();
    }

    /** Renvoie le contenu du jeton s'il est authentique et non expiré, sinon rien. */
    public Optional<Claims> lire(String token) {
        try {
            return Optional.of(Jwts.parser()
                    .verifyWith(cle)
                    .requireIssuer(EMETTEUR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Optional<String> extraireEmail(String token) {
        return lire(token).map(Claims::getSubject);
    }

    public long getDureeSecondes() {
        return dureeSecondes;
    }
}