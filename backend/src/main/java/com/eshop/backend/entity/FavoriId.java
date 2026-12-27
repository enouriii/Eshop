package com.eshop.backend.entity;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record FavoriId(Long utilisateurId, Long produitId) implements Serializable {
}
