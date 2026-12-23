package com.eshop.backend.entity;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'une commande (règle de gestion RG05) :
 * EN_ATTENTE → PAYEE → EXPEDIEE → LIVREE, avec ANNULEE possible tant que la commande n'est pas expédiée.
 */
public enum StatutCommande {
    EN_ATTENTE,
    PAYEE,
    EXPEDIEE,
    LIVREE,
    ANNULEE;

    public Set<StatutCommande> suivantsPossibles() {
        return switch (this) {
            case EN_ATTENTE -> EnumSet.of(PAYEE, ANNULEE);
            case PAYEE -> EnumSet.of(EXPEDIEE, ANNULEE);
            case EXPEDIEE -> EnumSet.of(LIVREE);
            case LIVREE, ANNULEE -> EnumSet.noneOf(StatutCommande.class);
        };
    }

    public boolean peutPasserA(StatutCommande cible) {
        return suivantsPossibles().contains(cible);
    }

    public boolean estAnnulable() {
        return peutPasserA(ANNULEE);
    }

    public boolean estTerminal() {
        return suivantsPossibles().isEmpty();
    }
}
