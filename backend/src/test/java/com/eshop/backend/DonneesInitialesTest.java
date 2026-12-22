package com.eshop.backend;

import com.eshop.backend.config.DonneesInitiales;
import com.eshop.backend.config.DonneesInitiales.CategorieSeed;
import com.eshop.backend.config.DonneesInitiales.ProduitSeed;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class DonneesInitialesTest {

    private final List<CategorieSeed> categories = DonneesInitiales.categoriesInitiales();
    private final List<ProduitSeed> produits = DonneesInitiales.produitsInitiaux();

    @Test
    void ilYACinqCategoriesEtTrenteProduits() {
        assertThat(categories).hasSize(5);
        assertThat(produits).hasSize(30);
    }

    @Test
    void chaqueCategorieContientSixProduits() {
        for (CategorieSeed categorie : categories) {
            assertThat(produits.stream().filter(p -> p.categorie().equals(categorie.nom())).count())
                    .as(categorie.nom()).isEqualTo(6);
        }
    }

    @Test
    void lesNomsEtLesImagesSontUniques() {
        assertThat(produits.stream().map(ProduitSeed::nom).collect(Collectors.toSet())).hasSize(30);
        assertThat(produits.stream().map(ProduitSeed::image).collect(Collectors.toSet())).hasSize(30);
    }

    @Test
    void chaqueProduitEstRattacheAUneCategorieExistante() {
        Set<String> noms = categories.stream().map(CategorieSeed::nom).collect(Collectors.toSet());
        assertThat(produits).allMatch(p -> noms.contains(p.categorie()));
    }

    @Test
    void lesValeursSontValides() {
        for (ProduitSeed p : produits) {
            assertThat(new BigDecimal(p.prix()).signum()).as(p.nom()).isPositive();
            assertThat(p.stock()).as(p.nom()).isGreaterThanOrEqualTo(0);
            assertThat(p.nom().length()).isLessThanOrEqualTo(150);
            assertThat(p.image()).matches("[a-z0-9-]+");
        }
    }

    @Test
    void ilYADesCasDeRuptureEtDeStockFaiblePourLaDemonstration() {
        assertThat(produits.stream().filter(p -> p.stock() == 0).count()).isGreaterThanOrEqualTo(2);
        assertThat(produits.stream().filter(p -> p.stock() >= 1 && p.stock() <= 5).count())
                .isGreaterThanOrEqualTo(3);
    }
}