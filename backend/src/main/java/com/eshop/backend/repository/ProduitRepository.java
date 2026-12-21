package com.eshop.backend.repository;

import com.eshop.backend.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProduitRepository
        extends JpaRepository<Produit, Long>, JpaSpecificationExecutor<Produit> {

    boolean existsByCategorieId(Long categorieId);
}