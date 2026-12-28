package com.eshop.backend.controller;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.service.AdminProduitService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/produits")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProduitController {

    public record StockRequest(
            @NotNull @PositiveOrZero(message = "Le stock ne peut pas être négatif") Integer stock) {
    }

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

    @PatchMapping("/{id}/stock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modifierStock(@PathVariable Long id, @Valid @RequestBody StockRequest requete) {
        service.modifierStock(id, requete.stock());
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> supprimer(@PathVariable Long id) {
        return Map.of("efface", service.supprimer(id));
    }
}
