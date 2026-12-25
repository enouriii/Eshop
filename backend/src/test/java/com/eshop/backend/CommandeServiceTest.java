package com.eshop.backend;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.dto.CommandeRequest;
import com.eshop.backend.dto.LigneCommandeRequest;
import com.eshop.backend.entity.Adresse;
import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.exception.StockInsuffisantException;
import com.eshop.backend.repository.AdresseRepository;
import com.eshop.backend.repository.CommandeRepository;
import com.eshop.backend.repository.ProduitRepository;
import com.eshop.backend.repository.UtilisateurRepository;
import com.eshop.backend.service.CommandeService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommandeServiceTest {

    private static final String EMAIL = "client@exemple.com";

    private final UtilisateurRepository utilisateurRepository = mock(UtilisateurRepository.class);
    private final AdresseRepository adresseRepository = mock(AdresseRepository.class);
    private final ProduitRepository produitRepository = mock(ProduitRepository.class);
    private final CommandeRepository commandeRepository = mock(CommandeRepository.class);
    private final CommandeService service =
            new CommandeService(utilisateurRepository, adresseRepository, produitRepository, commandeRepository);

    private final Utilisateur client = utilisateur(3L, EMAIL);
    private final Adresse adresse = adresse(7L, client);

    // ------------------------------------------------------------------ outils

    private static Utilisateur utilisateur(long id, String email) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(id);
        utilisateur.setEmail(email);
        return utilisateur;
    }

    private static Adresse adresse(long id, Utilisateur proprietaire) {
        Adresse adresse = new Adresse();
        adresse.setId(id);
        adresse.setRue("12 rue de la République");
        adresse.setVille("Tunis");
        adresse.setCodePostal("1000");
        adresse.setPays("Tunisie");
        adresse.setUtilisateur(proprietaire);
        return adresse;
    }

    private static Produit produit(long id, String nom, String prix, int stock) {
        Produit produit = new Produit();
        produit.setId(id);
        produit.setNom(nom);
        produit.setPrix(new BigDecimal(prix));
        produit.setStock(stock);
        produit.setActif(true);
        return produit;
    }

    private static CommandeRequest demande(long produitId, int quantite) {
        return new CommandeRequest(7L, List.of(new LigneCommandeRequest(produitId, quantite)));
    }

    private static CommandeRequest demande(LigneCommandeRequest... lignes) {
        return new CommandeRequest(7L, List.of(lignes));
    }

    /** Branche les faux repositories : le client, son adresse, et les produits « en base ». */
    private void preparer(Produit... produitsEnBase) {
        when(utilisateurRepository.findByEmail(EMAIL)).thenReturn(Optional.of(client));
        when(adresseRepository.findByIdAndUtilisateurId(7L, 3L)).thenReturn(Optional.of(adresse));
        when(produitRepository.findAllByIdInOrderById(anyCollection())).thenReturn(List.of(produitsEnBase));
        when(commandeRepository.save(any(Commande.class))).thenAnswer(appel -> appel.getArgument(0));
    }

    private static int statutHttp(Throwable erreur) {
        return ((ResponseStatusException) erreur).getStatusCode().value();
    }

    // ------------------------------------------------------------------ cas de réussite

    @Test
    void uneCommandeValideDecrementeLeStockEtCalculeLeTotal() {
        Produit lampe = produit(5, "Lampe de bureau LED", "49.90", 22);
        Produit souris = produit(6, "Souris sans fil", "35.00", 3);
        preparer(lampe, souris);

        CommandeDto commande = service.creer(EMAIL,
                demande(new LigneCommandeRequest(5L, 2), new LigneCommandeRequest(6L, 1)));

        assertThat(commande.statut()).isEqualTo(StatutCommande.EN_ATTENTE);
        assertThat(commande.total()).isEqualByComparingTo("134.80");
        assertThat(commande.lignes()).hasSize(2);
        assertThat(commande.lignes().get(0).prixUnitaire()).isEqualByComparingTo("49.90");
        assertThat(commande.lignes().get(0).sousTotal()).isEqualByComparingTo("99.80");
        assertThat(commande.adresse().ville()).isEqualTo("Tunis");
        assertThat(lampe.getStock()).isEqualTo(20);
        assertThat(souris.getStock()).isEqualTo(2);
        verify(commandeRepository).save(any(Commande.class));
    }

    @Test
    void lesLignesDuMemeProduitSontFusionnees() {
        Produit lampe = produit(5, "Lampe de bureau LED", "49.90", 22);
        preparer(lampe);

        CommandeDto commande = service.creer(EMAIL,
                demande(new LigneCommandeRequest(5L, 1), new LigneCommandeRequest(5L, 2)));

        assertThat(commande.lignes()).hasSize(1);
        assertThat(commande.lignes().get(0).quantite()).isEqualTo(3);
        assertThat(commande.total()).isEqualByComparingTo("149.70");
        assertThat(lampe.getStock()).isEqualTo(19);
    }

    // ------------------------------------------------------------------ stock

    @Test
    void unStockInsuffisantEstRefuseEtRienNEstModifie() {
        Produit souris = produit(6, "Souris sans fil", "35.00", 3);
        preparer(souris);

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(6, 5)));

        assertThat(erreur).isInstanceOf(StockInsuffisantException.class);
        StockInsuffisantException conflit = (StockInsuffisantException) erreur;
        assertThat(conflit.getDetails().keySet()).containsExactly("6");
        assertThat(conflit.getDetails().get("6")).contains("5 demandé(s), 3 disponible(s)");
        assertThat(souris.getStock()).isEqualTo(3);
        verify(commandeRepository, never()).save(any(Commande.class));
    }

    @Test
    void tousLesProblemesSontSignalesEnUneFoisEtAucunStockNEstTouche() {
        Produit lampe = produit(5, "Lampe de bureau LED", "49.90", 22);
        Produit souris = produit(6, "Souris sans fil", "35.00", 3);
        Produit bouilloire = produit(8, "Bouilloire inox", "54.90", 4);
        preparer(lampe, souris, bouilloire);

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(
                new LigneCommandeRequest(5L, 1),
                new LigneCommandeRequest(6L, 5),
                new LigneCommandeRequest(8L, 10))));

        assertThat(erreur).isInstanceOf(StockInsuffisantException.class);
        assertThat(((StockInsuffisantException) erreur).getDetails().keySet())
                .containsExactlyInAnyOrder("6", "8");
        // La lampe était disponible, mais comme la commande échoue, son stock reste intact
        assertThat(lampe.getStock()).isEqualTo(22);
        verify(commandeRepository, never()).save(any(Commande.class));
    }

    @Test
    void uneRuptureDeStockEstRefusee() {
        preparer(produit(9, "Clavier mécanique", "129.00", 0));

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(9, 1)));

        assertThat(erreur).isInstanceOf(StockInsuffisantException.class);
        assertThat(((StockInsuffisantException) erreur).getDetails().get("9")).contains("0 disponible(s)");
    }

    @Test
    void unProduitDesactiveEstRefuse() {
        Produit retire = produit(10, "Ancien modèle", "20.00", 50);
        retire.setActif(false);
        preparer(retire);

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(10, 1)));

        assertThat(erreur).isInstanceOf(StockInsuffisantException.class);
        assertThat(((StockInsuffisantException) erreur).getDetails().get("10")).contains("n'est plus disponible");
        assertThat(retire.getStock()).isEqualTo(50);
    }

    // ------------------------------------------------------------------ requêtes invalides

    @Test
    void unProduitInconnuEstRefuseEn400() {
        preparer();

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(99, 1)));

        assertThat(erreur).isInstanceOf(ResponseStatusException.class);
        assertThat(statutHttp(erreur)).isEqualTo(400);
        assertThat(erreur.getMessage()).contains("Produit introuvable");
        verify(commandeRepository, never()).save(any(Commande.class));
    }

    @Test
    void laQuantiteTotaleParProduitEstLimiteeA99() {
        preparer(produit(5, "Lampe de bureau LED", "49.90", 500));

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL,
                demande(new LigneCommandeRequest(5L, 60), new LigneCommandeRequest(5L, 50))));

        assertThat(erreur).isInstanceOf(ResponseStatusException.class);
        assertThat(statutHttp(erreur)).isEqualTo(400);
        assertThat(erreur.getMessage()).contains("99");
    }

    @Test
    void uneAdresseQuiNAppartientPasAuClientEstRefusee() {
        preparer(produit(5, "Lampe de bureau LED", "49.90", 22));
        when(adresseRepository.findByIdAndUtilisateurId(7L, 3L)).thenReturn(Optional.empty());

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(5, 1)));

        assertThat(statutHttp(erreur)).isEqualTo(400);
        assertThat(erreur.getMessage()).contains("Adresse de livraison introuvable");
        verify(commandeRepository, never()).save(any(Commande.class));
    }

    @Test
    void uneAdresseArchiveeEstRefusee() {
        preparer(produit(5, "Lampe de bureau LED", "49.90", 22));
        adresse.setActif(false);

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(5, 1)));

        assertThat(statutHttp(erreur)).isEqualTo(400);
    }

    @Test
    void unCompteInconnuEstRefuseEn401() {
        preparer(produit(5, "Lampe de bureau LED", "49.90", 22));
        when(utilisateurRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        Throwable erreur = catchThrowable(() -> service.creer(EMAIL, demande(5, 1)));

        assertThat(statutHttp(erreur)).isEqualTo(401);
    }
}
