package com.eshop.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "commande", indexes = {
        @Index(name = "idx_commande_utilisateur", columnList = "utilisateur_id"),
        @Index(name = "idx_commande_statut", columnList = "statut")
})
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCommande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adresse_id", nullable = false)
    private Adresse adresse;

    // La commande « possède » ses lignes : elles sont enregistrées et supprimées avec elle
    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    @PrePersist
    void avantCreation() {
        if (dateCommande == null) {
            dateCommande = LocalDateTime.now();
        }
    }

    public void ajouterLigne(LigneCommande ligne) {
        ligne.setCommande(this);
        lignes.add(ligne);
    }

    /** Règle RG04 : le total est toujours calculé par le serveur, jamais reçu du client. */
    public void recalculerTotal() {
        total = lignes.stream()
                .map(LigneCommande::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Règle RG05 : seules les transitions autorisées sont acceptées. */
    public void changerStatut(StatutCommande cible) {
        if (!statut.peutPasserA(cible)) {
            throw new IllegalStateException("Transition interdite : " + statut + " vers " + cible);
        }
        statut = cible;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDateCommande() { return dateCommande; }

    public StatutCommande getStatut() { return statut; }

    public BigDecimal getTotal() { return total; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public Adresse getAdresse() { return adresse; }
    public void setAdresse(Adresse adresse) { this.adresse = adresse; }

    public List<LigneCommande> getLignes() { return Collections.unmodifiableList(lignes); }
}
