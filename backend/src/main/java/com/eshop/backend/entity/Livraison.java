package com.eshop.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "livraison")
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id", unique = true, nullable = false)
    private Commande commande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livreur_id", nullable = false)
    private Utilisateur livreur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutLivraison statut = StatutLivraison.AFFECTEE;

    private LocalDateTime dateAffectation;
    private LocalDateTime dateExpedition;
    private LocalDateTime dateLivraison;

    protected Livraison() {
    }

    public Livraison(Commande commande, Utilisateur livreur) {
        this.commande = commande;
        this.livreur = livreur;
        this.dateAffectation = LocalDateTime.now();
    }

    public void reaffecter(Utilisateur nouveau) {
        livreur = nouveau;
        dateAffectation = LocalDateTime.now();
    }

    public void expedier() {
        statut = StatutLivraison.EXPEDIEE;
        dateExpedition = LocalDateTime.now();
    }

    public void livrer() {
        statut = StatutLivraison.LIVREE;
        dateLivraison = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Commande getCommande() { return commande; }
    public Utilisateur getLivreur() { return livreur; }
    public StatutLivraison getStatut() { return statut; }
    public LocalDateTime getDateAffectation() { return dateAffectation; }
    public LocalDateTime getDateExpedition() { return dateExpedition; }
    public LocalDateTime getDateLivraison() { return dateLivraison; }
}
