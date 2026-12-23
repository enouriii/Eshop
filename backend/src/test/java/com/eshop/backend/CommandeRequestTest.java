package com.eshop.backend;

import com.eshop.backend.dto.CommandeRequest;
import com.eshop.backend.dto.LigneCommandeRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class CommandeRequestTest {

    private static final Validator VALIDATEUR = Validation.buildDefaultValidatorFactory().getValidator();

    private static Set<String> champsEnErreur(CommandeRequest requete) {
        return VALIDATEUR.validate(requete).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    private static CommandeRequest avecUneLigne(Long produitId, Integer quantite) {
        return new CommandeRequest(1L, List.of(new LigneCommandeRequest(produitId, quantite)));
    }

    @Test
    void uneRequeteValideNeDonneAucuneErreur() {
        assertThat(champsEnErreur(avecUneLigne(5L, 2))).isEmpty();
    }

    @Test
    void lAdresseEstObligatoire() {
        CommandeRequest requete = new CommandeRequest(null, List.of(new LigneCommandeRequest(5L, 1)));

        assertThat(champsEnErreur(requete)).contains("adresseId");
    }

    @Test
    void laCommandeDoitContenirAuMoinsUneLigne() {
        assertThat(champsEnErreur(new CommandeRequest(1L, List.of()))).contains("lignes");
        assertThat(champsEnErreur(new CommandeRequest(1L, null))).contains("lignes");
    }

    @Test
    void laQuantiteDoitEtreComprisEntre1Et99() {
        assertThat(champsEnErreur(avecUneLigne(5L, 0))).contains("lignes[0].quantite");
        assertThat(champsEnErreur(avecUneLigne(5L, -3))).contains("lignes[0].quantite");
        assertThat(champsEnErreur(avecUneLigne(5L, 100))).contains("lignes[0].quantite");
        assertThat(champsEnErreur(avecUneLigne(5L, null))).contains("lignes[0].quantite");
        assertThat(champsEnErreur(avecUneLigne(5L, 99))).isEmpty();
    }

    @Test
    void leProduitEstObligatoireDansChaqueLigne() {
        assertThat(champsEnErreur(avecUneLigne(null, 1))).contains("lignes[0].produitId");
    }

    @Test
    void uneCommandeNePeutPasDepasserCinquanteLignes() {
        List<LigneCommandeRequest> lignes = new ArrayList<>();
        for (long i = 1; i <= 51; i++) {
            lignes.add(new LigneCommandeRequest(i, 1));
        }

        assertThat(champsEnErreur(new CommandeRequest(1L, lignes))).contains("lignes");
    }

    @Test
    void laRequeteNeContientAucunChampSensible() {
        // Règle RG04 : le client n'envoie jamais de prix, de total, de statut ni d'identifiant d'utilisateur
        assertThat(noms(CommandeRequest.class)).containsExactlyInAnyOrder("adresseId", "lignes");
        assertThat(noms(LigneCommandeRequest.class)).containsExactlyInAnyOrder("produitId", "quantite");
    }

    private static List<String> noms(Class<? extends Record> type) {
        return Arrays.stream(type.getRecordComponents()).map(RecordComponent::getName).toList();
    }
}
