package com.eshop.backend.dto;

import com.eshop.backend.entity.Adresse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdresseDto(
        Long id,

        @NotBlank(message = "La rue est obligatoire")
        @Size(max = 200, message = "La rue ne doit pas dépasser 200 caractères")
        String rue,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères")
        String ville,

        @NotBlank(message = "Le code postal est obligatoire")
        @Size(max = 10, message = "Le code postal ne doit pas dépasser 10 caractères")
        @Pattern(regexp = "^[A-Za-z0-9 -]*$", message = "Le code postal contient des caractères non autorisés")
        String codePostal,

        @NotBlank(message = "Le pays est obligatoire")
        @Size(max = 60, message = "Le pays ne doit pas dépasser 60 caractères")
        String pays
) {
    public static AdresseDto de(Adresse a) {
        return new AdresseDto(a.getId(), a.getRue(), a.getVille(), a.getCodePostal(), a.getPays());
    }
}
