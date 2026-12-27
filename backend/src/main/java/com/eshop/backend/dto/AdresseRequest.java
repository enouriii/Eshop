package com.eshop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdresseRequest(
        @NotBlank(message = "La rue est obligatoire") @Size(max = 150) String rue,
        @NotBlank(message = "La ville est obligatoire") @Size(max = 100) String ville,
        @NotBlank(message = "Le code postal est obligatoire") @Size(max = 10) String codePostal,
        @NotBlank(message = "Le pays est obligatoire") @Size(max = 60) String pays) {
}
