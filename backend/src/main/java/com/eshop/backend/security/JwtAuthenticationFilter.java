package com.eshop.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIXE = "Bearer ";

    private final JwtService jwtService;
    private final UtilisateurDetailsService detailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UtilisateurDetailsService detailsService) {
        this.jwtService = jwtService;
        this.detailsService = detailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete,
                                    HttpServletResponse reponse,
                                    FilterChain chaine) throws ServletException, IOException {

        String entete = requete.getHeader(HttpHeaders.AUTHORIZATION);

        if (entete != null && entete.startsWith(PREFIXE)
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = entete.substring(PREFIXE.length()).trim();
            Optional<String> email = jwtService.extraireEmail(token);

            if (email.isPresent()) {
                try {
                    UserDetails utilisateur = detailsService.loadUserByUsername(email.get());
                    if (utilisateur.isEnabled()) {
                        UsernamePasswordAuthenticationToken authentification =
                                UsernamePasswordAuthenticationToken.authenticated(
                                        utilisateur, null, utilisateur.getAuthorities());
                        authentification.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(requete));
                        SecurityContextHolder.getContext().setAuthentication(authentification);
                    }
                } catch (UsernameNotFoundException e) {
                    // Compte supprimé : on n'authentifie pas
                }
            }
        }

        chaine.doFilter(requete, reponse);
    }
}