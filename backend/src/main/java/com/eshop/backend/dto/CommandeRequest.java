package com.eshop.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Ce que le client envoie pour commander : une adresse et des lignes (produit, quantité).
 * Volontairement AUCUN prix, total, statut ni identifiant d'utilisateur :
 * le serveur les détermine lui-même (règle RG04, jeton JWT).
 */
public record CommandeRequest(

        @NotNull(message = "L'adresse de livraison est obligatoire")
        Long adresseId,

        @NotEmpty(message = "La commande doit contenir au moins un produit")
        @Size(max = 50, message = "Une commande ne peut pas contenir plus de 50 lignes")
        @Valid
        List<LigneCommandeRequest> lignes
) {}
