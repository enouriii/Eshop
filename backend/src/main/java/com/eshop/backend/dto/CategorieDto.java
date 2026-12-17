package com.eshop.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategorieDto(
        Long id,
        @NotBlank @Size(max = 100) String nom,
        @Size(max = 500) String description
) {}