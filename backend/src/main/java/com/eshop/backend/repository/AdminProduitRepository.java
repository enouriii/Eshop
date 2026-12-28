package com.eshop.backend.repository;

import com.eshop.backend.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdminProduitRepository extends JpaRepository<Produit, Long> {

    Page<Produit> findByNomContainingIgnoreCase(String nom, Pageable pageable);

    @Query("select count(l) > 0 from LigneCommande l where l.produit.id = :id")
    boolean estCommande(@Param("id") Long id);

    @Query("select count(f) > 0 from Favori f where f.produit.id = :id")
    boolean estFavori(@Param("id") Long id);
}
