package com.eshop.backend.controller;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.entity.Role;
import com.eshop.backend.service.AdminUtilisateurService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUtilisateurController {

    public record Activation(@NotNull Boolean actif) {
    }

    public record NouveauLivreur(
            @NotBlank @Size(max = 100) String nom,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72, message = "8 à 72 caractères") String motDePasse,
            @NotBlank @Size(max = 20) String telephone) {

        @Override
        public String toString() {
            return "NouveauLivreur[masqué]";
        }
    }

    private final AdminUtilisateurService service;

    public AdminUtilisateurController(AdminUtilisateurService service) {
        this.service = service;
    }

    @GetMapping("/utilisateurs")
    public PageDto<AdminUtilisateurService.Compte> lister(@RequestParam(defaultValue = "CLIENT") Role role,
                                                          @RequestParam(defaultValue = "0") int page) {
        return service.lister(role, page);
    }

    @PatchMapping("/utilisateurs/{id}/actif")
    public AdminUtilisateurService.Compte changerActif(@PathVariable Long id, @Valid @RequestBody Activation a) {
        return service.changerActif(id, a.actif());
    }

    @PostMapping("/livreurs")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUtilisateurService.Compte creerLivreur(@Valid @RequestBody NouveauLivreur l) {
        return service.creerLivreur(l.nom(), l.prenom(), l.email(), l.motDePasse(), l.telephone());
    }
}
