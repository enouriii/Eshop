package com.eshop.backend;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.entity.Adresse;
import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.LigneCommande;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.entity.Utilisateur;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandeTest {

    private static Produit produit(long id, String nom) {
        Produit produit = new Produit();
        produit.setId(id);
        produit.setNom(nom);
        return produit;
    }

    private static LigneCommande ligne(Produit produit, int quantite, String prixUnitaire) {
        LigneCommande ligne = new LigneCommande();
        ligne.setProduit(produit);
        ligne.setQuantite(quantite);
        ligne.setPrixUnitaire(new BigDecimal(prixUnitaire));
        return ligne;
    }

    @Test
    void uneNouvelleCommandeEstEnAttenteAvecUnTotalNul() {
        Commande commande = new Commande();

        assertThat(commande.getStatut()).isEqualTo(StatutCommande.EN_ATTENTE);
        assertThat(commande.getTotal()).isEqualByComparingTo("0");
        assertThat(commande.getLignes()).isEmpty();
    }

    @Test
    void ajouterUneLigneLaRattacheALaCommande() {
        Commande commande = new Commande();
        LigneCommande ligne = ligne(produit(1, "Lampe"), 1, "10.00");

        commande.ajouterLigne(ligne);

        assertThat(ligne.getCommande()).isSameAs(commande);
        assertThat(commande.getLignes()).hasSize(1);
    }

    @Test
    void leTotalEstLaSommeDesSousTotauxAvecDeuxDecimales() {
        Commande commande = new Commande();
        commande.ajouterLigne(ligne(produit(1, "Lampe"), 2, "39.90"));
        commande.ajouterLigne(ligne(produit(2, "Casque"), 1, "129.50"));

        commande.recalculerTotal();

        assertThat(commande.getTotal()).isEqualByComparingTo("209.30");
        assertThat(commande.getTotal().scale()).isEqualTo(2);
    }

    @Test
    void lesMontantsDecimauxRestentExacts() {
        Commande commande = new Commande();
        commande.ajouterLigne(ligne(produit(1, "Article"), 3, "19.99"));

        commande.recalculerTotal();

        assertThat(commande.getTotal()).isEqualByComparingTo("59.97");
    }

    @Test
    void lesTransitionsDeStatutSontControlees() {
        Commande commande = new Commande();

        assertThatThrownBy(() -> commande.changerStatut(StatutCommande.LIVREE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Transition interdite");

        commande.changerStatut(StatutCommande.PAYEE);
        commande.changerStatut(StatutCommande.EXPEDIEE);
        assertThatThrownBy(() -> commande.changerStatut(StatutCommande.ANNULEE))
                .isInstanceOf(IllegalStateException.class);

        commande.changerStatut(StatutCommande.LIVREE);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.LIVREE);
    }

    @Test
    void laListeDeLignesNEstPasModifiableDepuisLExterieur() {
        Commande commande = new Commande();

        assertThatThrownBy(() -> commande.getLignes().add(new LigneCommande()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void leDtoContientLAdresseLesLignesEtLeTotal() {
        Utilisateur client = new Utilisateur();
        client.setId(3L);

        Adresse adresse = new Adresse();
        adresse.setId(7L);
        adresse.setRue("12 rue de la République");
        adresse.setVille("Tunis");
        adresse.setCodePostal("1000");
        adresse.setPays("Tunisie");
        adresse.setUtilisateur(client);

        Commande commande = new Commande();
        commande.setId(42L);
        commande.setUtilisateur(client);
        commande.setAdresse(adresse);
        commande.ajouterLigne(ligne(produit(5, "Lampe de bureau LED"), 2, "49.90"));
        commande.recalculerTotal();

        CommandeDto dto = CommandeDto.de(commande);

        assertThat(dto.id()).isEqualTo(42L);
        assertThat(dto.statut()).isEqualTo(StatutCommande.EN_ATTENTE);
        assertThat(dto.total()).isEqualByComparingTo("99.80");
        assertThat(dto.adresse().ville()).isEqualTo("Tunis");
        assertThat(dto.lignes()).hasSize(1);
        assertThat(dto.lignes().get(0).produitNom()).isEqualTo("Lampe de bureau LED");
        assertThat(dto.lignes().get(0).sousTotal()).isEqualByComparingTo("99.80");
    }
}
