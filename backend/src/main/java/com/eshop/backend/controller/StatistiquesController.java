package com.eshop.backend.controller;

import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.repository.StatistiquesRepository;
import com.eshop.backend.service.StatistiquesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/statistiques")
@PreAuthorize("hasRole('ADMIN')")
public class StatistiquesController {

    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping("/totaux")
    public Map<String, Long> totaux() {
        return service.totaux();
    }

    @GetMapping("/chiffre-affaires")
    public List<StatistiquesRepository.Mois> chiffreAffaires() {
        return service.chiffreAffaires();
    }

    @GetMapping("/top-produits")
    public List<StatistiquesRepository.TopProduit> topProduits() {
        return service.top5();
    }

    @GetMapping("/commandes-par-statut")
    public Map<StatutCommande, Long> parStatut() {
        return service.parStatut();
    }
}
