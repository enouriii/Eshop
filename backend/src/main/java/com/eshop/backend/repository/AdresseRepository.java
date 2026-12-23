package com.eshop.backend.repository;

import com.eshop.backend.entity.Adresse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdresseRepository extends JpaRepository<Adresse, Long> {

    List<Adresse> findByUtilisateurIdAndActifTrueOrderByIdDesc(Long utilisateurId);

    // Règle RG07 : on cherche toujours « cette adresse ET ce propriétaire »
    Optional<Adresse> findByIdAndUtilisateurId(Long id, Long utilisateurId);
}
