package com.eshop.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class ReponsesSecurite implements AuthenticationEntryPoint, AccessDeniedHandler {

    // 401 : pas authentifié (jeton absent, invalide ou expiré)
    @Override
    public void commence(HttpServletRequest requete, HttpServletResponse reponse,
                         AuthenticationException ex) throws IOException {
        reponse.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        ecrire(requete, reponse, HttpStatus.UNAUTHORIZED,
                "Authentification requise : jeton absent, invalide ou expiré");
    }

    // 403 : authentifié, mais sans le droit d'accès
    @Override
    public void handle(HttpServletRequest requete, HttpServletResponse reponse,
                       AccessDeniedException ex) throws IOException {
        ecrire(requete, reponse, HttpStatus.FORBIDDEN,
                "Accès refusé : droits insuffisants");
    }

    private void ecrire(HttpServletRequest requete, HttpServletResponse reponse,
                        HttpStatus statut, String message) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType("application/json");
        reponse.setCharacterEncoding("UTF-8");
        String json = """
                {"horodatage":"%s","status":%d,"erreur":"%s","message":"%s","chemin":"%s","details":{}}
                """.formatted(Instant.now(), statut.value(), statut.getReasonPhrase(),
                echapper(message), echapper(requete.getRequestURI()));
        reponse.getWriter().write(json);
    }

    private String echapper(String texte) {
        return texte.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}