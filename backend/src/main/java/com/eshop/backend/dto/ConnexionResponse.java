package com.eshop.backend.dto;

public record ConnexionResponse(
        String token,
        String type,
        long expiresIn,
        UtilisateurDto utilisateur
) {}