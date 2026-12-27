package com.eshop.backend.repository;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Paiement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    // Verrouille la commande du client : évite deux paiements en même temps
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Commande c where c.id = :id and c.utilisateur.email = :email")
    Optional<Commande> verrouillerCommande(@Param("id") Long id, @Param("email") String email);
}
