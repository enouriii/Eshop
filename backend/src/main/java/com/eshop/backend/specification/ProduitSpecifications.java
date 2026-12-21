package com.eshop.backend.specification;

import com.eshop.backend.entity.Produit;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ProduitSpecifications {

    public static final int MAX_TERMES = 5;

    private ProduitSpecifications() {
    }

    /** Le catalogue public ne montre que les produits actifs. */
    public static Specification<Produit> actif() {
        return (root, query, cb) -> cb.equal(root.<Boolean>get("actif"), true);
    }

    public static Specification<Produit> categorie(Long categorieId) {
        return (root, query, cb) -> cb.equal(root.get("categorie").<Long>get("id"), categorieId);
    }

    public static Specification<Produit> prixMin(BigDecimal prixMin) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("prix"), prixMin);
    }

    public static Specification<Produit> prixMax(BigDecimal prixMax) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("prix"), prixMax);
    }

    /** Chaque terme doit se trouver dans le nom OU dans la description. */
    public static Specification<Produit> motsCles(List<String> termes) {
        return (root, query, cb) -> {
            List<Predicate> parTerme = new ArrayList<>();
            for (String terme : termes) {
                String motif = "%" + echapperLike(terme.toLowerCase(Locale.ROOT)) + "%";
                parTerme.add(cb.or(
                        cb.like(cb.lower(root.<String>get("nom")), motif, '\\'),
                        cb.like(cb.lower(root.<String>get("description")), motif, '\\')));
            }
            return cb.and(parTerme.toArray(new Predicate[0]));
        };
    }

    /** "  Lampe   BUREAU " devient ["lampe", "bureau"] : minuscules, sans doublon, 5 mots au maximum. */
    public static List<String> decouperTermes(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return List.of();
        }
        return Arrays.stream(motCle.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .filter(terme -> !terme.isEmpty())
                .distinct()
                .limit(MAX_TERMES)
                .toList();
    }

    /** Neutralise les jokers du LIKE (% et _) et le caractère d'échappement lui-même. */
    public static String echapperLike(String texte) {
        return texte.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}