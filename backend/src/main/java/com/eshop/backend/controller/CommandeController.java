package com.eshop.backend.controller;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.dto.CommandeRequest;
import com.eshop.backend.service.CommandeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    /** Le client est identifié par son jeton : il ne peut jamais commander au nom de quelqu'un d'autre. */
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDto creer(@Valid @RequestBody CommandeRequest requete,
                             @AuthenticationPrincipal UserDetails utilisateur) {
        return commandeService.creer(utilisateur.getUsername(), requete);
    }
}
