package com.eshop.backend.repository;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Livraison;
import com.eshop.backend.entity.StatutCommande;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LivraisonRepository extends JpaRepository<Livraison, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Commande c where c.id = :id")
    Optional<Commande> verrouillerCommande(@Param("id") Long id);

    @Query("select c from Commande c where c.statut = :statut "
            + "and not exists (select l.id from Livraison l where l.commande = c) order by c.id")
    List<Commande> commandesSansLivreur(@Param("statut") StatutCommande statut);

    boolean existsByCommandeId(Long commandeId);

    List<Livraison> findByLivreurEmailOrderByIdDesc(String email);

    Optional<Livraison> findByIdAndLivreurEmail(Long id, String email);
}
