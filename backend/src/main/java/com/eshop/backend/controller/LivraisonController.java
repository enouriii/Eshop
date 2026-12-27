package com.eshop.backend.controller;

import com.eshop.backend.dto.LivraisonDto;
import com.eshop.backend.service.LivraisonService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livraisons")
@PreAuthorize("hasRole('LIVREUR')")
public class LivraisonController {

    private final LivraisonService service;

    public LivraisonController(LivraisonService service) {
        this.service = service;
    }

    @GetMapping("/disponibles")
    public List<LivraisonService.CommandeALivrer> disponibles() {
        return service.disponibles();
    }

    @GetMapping
    public List<LivraisonDto> mesLivraisons(@AuthenticationPrincipal UserDetails u) {
        return service.mesLivraisons(u.getUsername());
    }

    @PostMapping("/commandes/{commandeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public LivraisonDto prendreEnCharge(@PathVariable Long commandeId, @AuthenticationPrincipal UserDetails u) {
        return service.prendreEnCharge(commandeId, u.getUsername());
    }

    @PostMapping("/{id}/expedition")
    public LivraisonDto expedier(@PathVariable Long id, @AuthenticationPrincipal UserDetails u) {
        return service.expedier(id, u.getUsername());
    }

    @PostMapping("/{id}/livraison")
    public LivraisonDto livrer(@PathVariable Long id, @AuthenticationPrincipal UserDetails u) {
        return service.livrer(id, u.getUsername());
    }
}
