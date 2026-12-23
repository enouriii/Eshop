package com.eshop.backend.repository;

import com.eshop.backend.entity.Commande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    /** Historique d'un client, page par page. */
    Page<Commande> findByUtilisateurId(Long utilisateurId, Pageable pageable);

    /** Détail d'une commande d'un client (RG07), avec adresse, lignes et produits chargés en une requête. */
    @EntityGraph(attributePaths = {"adresse", "lignes", "lignes.produit"})
    Optional<Commande> findByIdAndUtilisateurId(Long id, Long utilisateurId);

    /** Détail d'une commande pour l'administration et la livraison (semaines suivantes). */
    @EntityGraph(attributePaths = {"adresse", "lignes", "lignes.produit"})
    Optional<Commande> findDetailById(Long id);

    boolean existsByAdresseId(Long adresseId);
}
