package com.eshop.backend.repository;

import com.eshop.backend.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Page<Produit> findByActifTrue(Pageable pageable);

    Page<Produit> findByCategorieIdAndActifTrue(Long categorieId, Pageable pageable);

    boolean existsByCategorieId(Long categorieId);
}