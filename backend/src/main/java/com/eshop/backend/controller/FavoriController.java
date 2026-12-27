package com.eshop.backend.controller;

import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.service.FavoriService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favoris")
@PreAuthorize("hasRole('CLIENT')")
public class FavoriController {

    private final FavoriService service;

    public FavoriController(FavoriService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProduitDto> lister(@AuthenticationPrincipal UserDetails u) {
        return service.lister(u.getUsername());
    }

    @PutMapping("/{produitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ajouter(@PathVariable Long produitId, @AuthenticationPrincipal UserDetails u) {
        service.ajouter(u.getUsername(), produitId);
    }

    @DeleteMapping("/{produitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(@PathVariable Long produitId, @AuthenticationPrincipal UserDetails u) {
        service.retirer(u.getUsername(), produitId);
    }
}
