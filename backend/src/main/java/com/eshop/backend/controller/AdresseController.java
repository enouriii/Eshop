package com.eshop.backend.controller;

import com.eshop.backend.dto.AdresseDto;
import com.eshop.backend.dto.AdresseRequest;
import com.eshop.backend.service.AdresseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/adresses")
@PreAuthorize("hasRole('CLIENT')")
public class AdresseController {

    private final AdresseService adresseService;

    public AdresseController(AdresseService adresseService) {
        this.adresseService = adresseService;
    }

    @GetMapping
    public List<AdresseDto> lister(@AuthenticationPrincipal UserDetails utilisateur) {
        return adresseService.lister(utilisateur.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdresseDto creer(@Valid @RequestBody AdresseRequest requete,
                            @AuthenticationPrincipal UserDetails utilisateur) {
        return adresseService.creer(utilisateur.getUsername(), requete);
    }

    @PutMapping("/{id}")
    public AdresseDto modifier(@PathVariable Long id, @Valid @RequestBody AdresseRequest requete,
                               @AuthenticationPrincipal UserDetails utilisateur) {
        return adresseService.modifier(id, utilisateur.getUsername(), requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @AuthenticationPrincipal UserDetails utilisateur) {
        adresseService.supprimer(id, utilisateur.getUsername());
    }
}
