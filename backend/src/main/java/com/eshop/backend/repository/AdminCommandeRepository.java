package com.eshop.backend.repository;

import com.eshop.backend.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AdminCommandeRepository extends JpaRepository<Commande, Long> {

    Page<Commande> findByStatut(StatutCommande statut, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Commande c where c.id = :id")
    Optional<Commande> verrouiller(@Param("id") Long id);

    @Query("select l from Livraison l where l.commande.id = :id")
    Optional<Livraison> livraisonDe(@Param("id") Long id);

    @Query("select u from Utilisateur u where u.role = :role and u.actif = true order by u.nom")
    List<Utilisateur> parRole(@Param("role") Role role);
}
