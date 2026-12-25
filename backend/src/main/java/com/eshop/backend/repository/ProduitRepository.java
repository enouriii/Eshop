package com.eshop.backend.repository;

import com.eshop.backend.entity.Produit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.List;

public interface ProduitRepository
        extends JpaRepository<Produit, Long>, JpaSpecificationExecutor<Produit> {

    boolean existsByCategorieId(Long categorieId);

    /**
     * Charge les produits ET les verrouille (SELECT ... FOR UPDATE) jusqu'à la fin de la transaction :
     * deux commandes simultanées ne peuvent pas lire le même stock en même temps.
     * Le tri par id garantit que toutes les transactions verrouillent dans le même ordre (pas d'interblocage).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Produit> findAllByIdInOrderById(Collection<Long> ids);
}
