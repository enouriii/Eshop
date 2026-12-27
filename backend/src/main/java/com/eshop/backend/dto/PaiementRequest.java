package com.eshop.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PaiementRequest(
        @NotNull @Pattern(regexp = "\\d{16}", message = "Le numéro doit contenir 16 chiffres") String numeroCarte,
        @NotNull @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Format attendu : MM/AA") String expiration,
        @NotNull @Pattern(regexp = "\\d{3}", message = "Le code contient 3 chiffres") String cvv) {

    // Empêche le numéro et le code d'apparaître dans un journal
    @Override
    public String toString() {
        return "PaiementRequest[masqué]";
    }
}
