package com.eshop.backend.service;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.dto.CommandeRequest;
import com.eshop.backend.dto.LigneCommandeRequest;
import com.eshop.backend.entity.Adresse;
import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.LigneCommande;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.entity.Utilisateur;
import com.eshop.backend.exception.StockInsuffisantException;
import com.eshop.backend.repository.AdresseRepository;
import com.eshop.backend.repository.CommandeRepository;
import com.eshop.backend.repository.ProduitRepository;
import com.eshop.backend.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommandeService {

    private static final int QUANTITE_MAX_PAR_PRODUIT = 99;

    private final UtilisateurRepository utilisateurRepository;
    private final AdresseRepository adresseRepository;
    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;

    public CommandeService(UtilisateurRepository utilisateurRepository,
                           AdresseRepository adresseRepository,
                           ProduitRepository produitRepository,
                           CommandeRepository commandeRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.adresseRepository = adresseRepository;
        this.produitRepository = produitRepository;
        this.commandeRepository = commandeRepository;
    }

    /**
     * Crée la commande d'un client. Tout se passe dans UNE transaction : si une vérification échoue,
     * rien n'est enregistré et aucun stock n'est modifié.
     */
    @Transactional
    public CommandeDto creer(String emailClient, CommandeRequest requete) {
        Utilisateur client = utilisateurRepository.findByEmail(emailClient)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable"));

        // RG07 : l'adresse doit appartenir au client et ne pas être archivée
        Adresse adresse = adresseRepository.findByIdAndUtilisateurId(requete.adresseId(), client.getId())
                .filter(a -> Boolean.TRUE.equals(a.getActif()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Adresse de livraison introuvable"));

        Map<Long, Integer> quantites = regrouper(requete.lignes());

        // Verrouille les produits jusqu'à la fin de la transaction, puis relit leur stock réel
        Map<Long, Produit> produits = produitRepository.findAllByIdInOrderById(quantites.keySet()).stream()
                .collect(Collectors.toMap(Produit::getId, produit -> produit, (a, b) -> a, LinkedHashMap::new));

        verifierExistence(quantites, produits);
        verifierDisponibilite(quantites, produits);

        // Toutes les vérifications sont passées : on peut modifier
        Commande commande = new Commande();
        commande.setUtilisateur(client);
        commande.setAdresse(adresse);

        for (Map.Entry<Long, Integer> demande : quantites.entrySet()) {
            Produit produit = produits.get(demande.getKey());
            int quantite = demande.getValue();

            produit.setStock(produit.getStock() - quantite);

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(quantite);
            ligne.setPrixUnitaire(produit.getPrix());   // RG04 : le prix vient de la base, jamais du client
            commande.ajouterLigne(ligne);
        }
        commande.recalculerTotal();                      // RG04 : le total aussi

        return CommandeDto.de(commandeRepository.save(commande));
    }

    /** Fusionne les lignes qui visent le même produit (le client a pu l'ajouter deux fois). */
    private Map<Long, Integer> regrouper(List<LigneCommandeRequest> lignes) {
        Map<Long, Integer> quantites = new LinkedHashMap<>();
        for (LigneCommandeRequest ligne : lignes) {
            if (ligne.quantite() == null || ligne.quantite() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être d'au moins 1");
            }
            quantites.merge(ligne.produitId(), ligne.quantite(), Integer::sum);
        }
        quantites.forEach((produitId, quantite) -> {
            if (quantite > QUANTITE_MAX_PAR_PRODUIT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La quantité totale d'un même produit ne peut pas dépasser "
                                + QUANTITE_MAX_PAR_PRODUIT + " (produit " + produitId + ")");
            }
        });
        return quantites;
    }

    private void verifierExistence(Map<Long, Integer> quantites, Map<Long, Produit> produits) {
        List<String> manquants = quantites.keySet().stream()
                .filter(id -> !produits.containsKey(id))
                .map(String::valueOf)
                .toList();
        if (!manquants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Produit introuvable : " + String.join(", ", manquants));
        }
    }

    /** Relève TOUS les problèmes d'un coup, pour que le client puisse tout corriger en une fois. */
    private void verifierDisponibilite(Map<Long, Integer> quantites, Map<Long, Produit> produits) {
        Map<String, String> problemes = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> demande : quantites.entrySet()) {
            Produit produit = produits.get(demande.getKey());
            int voulu = demande.getValue();

            if (!Boolean.TRUE.equals(produit.getActif())) {
                problemes.put(String.valueOf(produit.getId()),
                        "« " + produit.getNom() + " » n'est plus disponible");
            } else if (produit.getStock() < voulu) {
                problemes.put(String.valueOf(produit.getId()),
                        "« " + produit.getNom() + " » : " + voulu + " demandé(s), "
                                + produit.getStock() + " disponible(s)");
            }
        }
        if (!problemes.isEmpty()) {
            throw new StockInsuffisantException(problemes);
        }
    }
}
