package com.eshop.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "favori")
public class Favori {

    @EmbeddedId
    private FavoriId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("utilisateurId")
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("produitId")
    private Produit produit;

    protected Favori() {
    }

    public Favori(Utilisateur utilisateur, Produit produit) {
        this.id = new FavoriId(utilisateur.getId(), produit.getId());
        this.utilisateur = utilisateur;
        this.produit = produit;
    }

    public Produit getProduit() {
        return produit;
    }
}
