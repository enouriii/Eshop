package com.eshop.backend.controller;

import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public List<ProduitDto> lister() {
        return produitService.lister();
    }

    @GetMapping("/{id}")
    public ProduitDto detail(@PathVariable Long id) {
        return produitService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProduitDto creer(@Valid @RequestBody ProduitDto dto) {
        return produitService.creer(dto);
    }

    @PutMapping("/{id}")
    public ProduitDto modifier(@PathVariable Long id, @Valid @RequestBody ProduitDto dto) {
        return produitService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        produitService.supprimer(id);
    }
}