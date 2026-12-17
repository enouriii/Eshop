package com.eshop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProduitDto(
        Long id,
        @NotBlank @Size(max = 150) String nom,
        String description,
        @NotNull @Positive BigDecimal prix,
        @NotNull @PositiveOrZero Integer stock,
        @Size(max = 500) String imageUrl,
        Boolean actif,
        @NotNull Long categorieId,
        String categorieNom
) {}