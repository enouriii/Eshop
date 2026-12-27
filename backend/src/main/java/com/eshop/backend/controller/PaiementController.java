package com.eshop.backend.controller;

import com.eshop.backend.dto.PaiementDto;
import com.eshop.backend.dto.PaiementRequest;
import com.eshop.backend.entity.StatutPaiement;
import com.eshop.backend.service.PaiementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @PostMapping("/api/commandes/{id}/paiement")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<PaiementDto> payer(@PathVariable Long id,
                                             @Valid @RequestBody PaiementRequest requete,
                                             @AuthenticationPrincipal UserDetails utilisateur) {
        PaiementDto paiement = paiementService.payer(id, utilisateur.getUsername(), requete);
        HttpStatus code = paiement.statut() == StatutPaiement.REUSSI ? HttpStatus.CREATED : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(code).body(paiement);
    }
}
