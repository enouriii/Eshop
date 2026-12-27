package com.eshop.backend.repository;

import com.eshop.backend.entity.Favori;
import com.eshop.backend.entity.FavoriId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavoriRepository extends JpaRepository<Favori, FavoriId> {

    List<Favori> findByUtilisateurId(Long utilisateurId);
}
