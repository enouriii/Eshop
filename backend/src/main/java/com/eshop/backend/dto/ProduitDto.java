package com.eshop.backend.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import jakarta.validation.constraints.Pattern;

public record ProduitDto(
        Long id,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nom,

        @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères")
        String description,

        @NotNull(message = "Le prix est obligatoire")
        @Positive(message = "Le prix doit être supérieur à 0")
        @Digits(integer = 8, fraction = 2,
                message = "Le prix accepte au maximum 8 chiffres avant la virgule et 2 après")
        BigDecimal prix,

        @NotNull(message = "Le stock est obligatoire")
        @PositiveOrZero(message = "Le stock ne peut pas être négatif")
        Integer stock,

        @Size(max = 500, message = "L'adresse de l'image ne doit pas dépasser 500 caractères")
        @Pattern(regexp = "^(https?://\\S+|/images/produits/[A-Za-z0-9._-]+)?$",
                message = "L'image doit être une adresse http(s) ou un fichier du dossier /images/produits/")
        String imageUrl,

        Boolean actif,

        @NotNull(message = "La catégorie est obligatoire")
        Long categorieId,

        String categorieNom
) {}