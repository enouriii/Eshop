package com.eshop.backend.dto;

import com.eshop.backend.entity.Role;

public record UtilisateurDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        Role role
) {}