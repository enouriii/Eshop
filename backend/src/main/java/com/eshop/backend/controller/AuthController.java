package com.eshop.backend.controller;

import com.eshop.backend.dto.ConnexionRequest;
import com.eshop.backend.dto.ConnexionResponse;
import com.eshop.backend.dto.InscriptionRequest;
import com.eshop.backend.dto.UtilisateurDto;
import com.eshop.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto inscrire(@Valid @RequestBody InscriptionRequest requete) {
        return authService.inscrire(requete);
    }

    @PostMapping("/login")
    public ConnexionResponse connecter(@Valid @RequestBody ConnexionRequest requete) {
        return authService.connecter(requete);
    }
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UtilisateurDto moi(@AuthenticationPrincipal UserDetails utilisateur) {
        return authService.profil(utilisateur.getUsername());
    }
}