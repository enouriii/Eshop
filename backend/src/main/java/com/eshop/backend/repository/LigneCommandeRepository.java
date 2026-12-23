package com.eshop.backend.repository;

import com.eshop.backend.entity.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    List<LigneCommande> findByCommandeId(Long commandeId);

    /** Règle RG09 : un produit déjà commandé est désactivé, jamais supprimé. */
    boolean existsByProduitId(Long produitId);
}
