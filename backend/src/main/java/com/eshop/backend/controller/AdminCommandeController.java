package com.eshop.backend.controller;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.service.AdminCommandeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommandeController {

    public record Affectation(@NotNull Long livreurId) {
    }

    public record NouveauStatut(@NotNull StatutCommande statut) {
    }

    private final AdminCommandeService service;

    public AdminCommandeController(AdminCommandeService service) {
        this.service = service;
    }

    @GetMapping("/commandes")
    public PageDto<AdminCommandeService.Resume> lister(@RequestParam(required = false) StatutCommande statut,
                                                       @RequestParam(defaultValue = "0") int page) {
        return service.lister(statut, page);
    }

    @GetMapping("/commandes/{id}")
    public AdminCommandeService.Detail detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @GetMapping("/livreurs")
    public List<AdminCommandeService.Livreur> livreurs() {
        return service.livreurs();
    }

    @PostMapping("/commandes/{id}/affectation")
    public AdminCommandeService.Detail affecter(@PathVariable Long id, @Valid @RequestBody Affectation a) {
        return service.affecter(id, a.livreurId());
    }

    @PatchMapping("/commandes/{id}/statut")
    public AdminCommandeService.Detail changerStatut(@PathVariable Long id, @Valid @RequestBody NouveauStatut s) {
        return service.changerStatut(id, s.statut());
    }
}
