package com.eshop.backend.repository;

import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.Utilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminUtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Page<Utilisateur> findByRole(Role role, Pageable pageable);

    Optional<Utilisateur> findByEmail(String email);
}
