package com.eshop.backend.controller;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.service.AdminProduitService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/produits")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProduitController {

    private final AdminProduitService service;

    public AdminProduitController(AdminProduitService service) {
        this.service = service;
    }

    @GetMapping
    public PageDto<ProduitDto> lister(@RequestParam(defaultValue = "") String q,
                                      @RequestParam(defaultValue = "0") int page) {
        return service.lister(q, page);
    }

    @GetMapping("/{id}")
    public ProduitDto trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> supprimer(@PathVariable Long id) {
        return Map.of("efface", service.supprimer(id));
    }
}
