package com.eshop.backend.controller;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.dto.ProduitFiltre;
import com.eshop.backend.service.ProduitService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public PageDto<ProduitDto> lister(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) BigDecimal prixMin,
            @RequestParam(required = false) BigDecimal prixMax,
            @ParameterObject @PageableDefault(size = 12, sort = "id") Pageable pageable) {
        return produitService.rechercher(new ProduitFiltre(q, categorieId, prixMin, prixMax), pageable);
    }

    @GetMapping("/{id}")
    public ProduitDto detail(@PathVariable Long id) {
        return produitService.trouver(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProduitDto creer(@Valid @RequestBody ProduitDto dto) {
        return produitService.creer(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProduitDto modifier(@PathVariable Long id, @Valid @RequestBody ProduitDto dto) {
        return produitService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        produitService.supprimer(id);
    }
}