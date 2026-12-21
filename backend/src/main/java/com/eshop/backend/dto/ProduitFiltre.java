package com.eshop.backend.dto;

import java.math.BigDecimal;

public record ProduitFiltre(
        String q,
        Long categorieId,
        BigDecimal prixMin,
        BigDecimal prixMax
) {}