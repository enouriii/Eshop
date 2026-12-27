package com.eshop.backend.controller;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.service.SuiviCommandeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commandes")
@PreAuthorize("hasRole('CLIENT')")
public class SuiviCommandeController {

    private final SuiviCommandeService service;

    public SuiviCommandeController(SuiviCommandeService service) {
        this.service = service;
    }

    @GetMapping
    public SuiviCommandeService.PageCommandes lister(@RequestParam(defaultValue = "0") int page,
                                                     @AuthenticationPrincipal UserDetails u) {
        return service.lister(u.getUsername(), page);
    }

    @GetMapping("/{id}")
    public CommandeDto detail(@PathVariable Long id, @AuthenticationPrincipal UserDetails u) {
        return service.detail(id, u.getUsername());
    }

    @PostMapping("/{id}/annulation")
    public CommandeDto annuler(@PathVariable Long id, @AuthenticationPrincipal UserDetails u) {
        return service.annuler(id, u.getUsername());
    }
}
