package com.eshop.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Une ligne demandée par le client : un produit et une quantité. Jamais de prix. */
public record LigneCommandeRequest(

        @NotNull(message = "Le produit est obligatoire")
        Long produitId,

        @NotNull(message = "La quantité est obligatoire")
        @Min(value = 1, message = "La quantité doit être d'au moins 1")
        @Max(value = 99, message = "La quantité ne peut pas dépasser 99")
        Integer quantite
) {}
