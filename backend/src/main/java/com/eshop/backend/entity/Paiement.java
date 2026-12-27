package com.eshop.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiement")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDateTime datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutPaiement statut;

    @Column(nullable = false, length = 4)
    private String quatreDerniers;

    // Plusieurs tentatives possibles pour une même commande
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Commande commande;

    protected Paiement() {
    }

    public Paiement(Commande commande, BigDecimal montant, StatutPaiement statut, String quatreDerniers) {
        this.commande = commande;
        this.montant = montant;
        this.statut = statut;
        this.quatreDerniers = quatreDerniers;
    }

    @PrePersist
    void dater() {
        datePaiement = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public BigDecimal getMontant() { return montant; }
    public LocalDateTime getDatePaiement() { return datePaiement; }
    public StatutPaiement getStatut() { return statut; }
    public String getQuatreDerniers() { return quatreDerniers; }
}
