package com.eshop.backend.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Au moins un produit de la commande est indisponible ou en quantité insuffisante.
 * Le détail (identifiant du produit → message) permet à l'interface d'indiquer les lignes à corriger.
 */
public class StockInsuffisantException extends RuntimeException {

    private final Map<String, String> details;

    public StockInsuffisantException(Map<String, String> details) {
        super("Certains produits ne sont plus disponibles en quantité suffisante");
        this.details = Collections.unmodifiableMap(new LinkedHashMap<>(details));
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
