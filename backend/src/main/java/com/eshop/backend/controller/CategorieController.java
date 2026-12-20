package com.eshop.backend.controller;

import com.eshop.backend.dto.CategorieDto;
import com.eshop.backend.service.CategorieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<CategorieDto> lister() {
        return categorieService.lister();
    }

    @GetMapping("/{id}")
    public CategorieDto detail(@PathVariable Long id) {
        return categorieService.trouver(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieDto creer(@Valid @RequestBody CategorieDto dto) {
        return categorieService.creer(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategorieDto modifier(@PathVariable Long id, @Valid @RequestBody CategorieDto dto) {
        return categorieService.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        categorieService.supprimer(id);
    }
}