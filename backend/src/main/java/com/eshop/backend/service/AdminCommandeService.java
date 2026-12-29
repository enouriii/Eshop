package com.eshop.backend.service;

import com.eshop.backend.dto.CommandeDto;
import com.eshop.backend.dto.PageDto;
import com.eshop.backend.entity.*;
import com.eshop.backend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AdminCommandeService {

    public record Resume(Long id, LocalDateTime dateCommande, StatutCommande statut, BigDecimal total, String client) {
    }

    public record Detail(CommandeDto commande, String client, String email, Long livreurId,
                         StatutLivraison statutLivraison) {
    }

    public record Livreur(Long id, String nom) {
    }

    private final AdminCommandeRepository repository;
    private final ProduitRepository produitRepository;

    public AdminCommandeService(AdminCommandeRepository repository, ProduitRepository produitRepository) {
        this.repository = repository;
        this.produitRepository = produitRepository;
    }

    @Transactional(readOnly = true)
    public PageDto<Resume> lister(StatutCommande statut, int page) {
        var pageable = PageRequest.of(Math.max(page, 0), 10, Sort.by(Sort.Direction.DESC, "id"));
        var commandes = statut == null ? repository.findAll(pageable) : repository.findByStatut(statut, pageable);
        return PageDto.de(commandes.map(c -> new Resume(c.getId(), c.getDateCommande(), c.getStatut(),
                c.getTotal(), nom(c.getUtilisateur()))));
    }

    @Transactional(readOnly = true)
    public Detail detail(Long id) {
        return versDetail(repository.findById(id).orElseThrow(this::introuvable));
    }

    @Transactional(readOnly = true)
    public List<Livreur> livreurs() {
        return repository.parRole(Role.LIVREUR).stream().map(u -> new Livreur(u.getId(), nom(u))).toList();
    }

    @Transactional
    public Detail affecter(Long id, Long livreurId) {
        Commande commande = repository.verrouiller(id).orElseThrow(this::introuvable);
        Utilisateur livreur = repository.parRole(Role.LIVREUR).stream()
                .filter(u -> u.getId().equals(livreurId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Livreur invalide"));
        if (commande.getStatut() != StatutCommande.PAYEE) {
            throw conflit("Seule une commande payée peut être affectée");
        }
        // Commande PAYEE : une livraison existante n'est pas encore expédiée
        repository.livraisonDe(id).ifPresentOrElse(
                l -> l.reaffecter(livreur),
                () -> creerLivraison(commande, livreur));
        return versDetail(commande);
    }

    @Transactional
    public Detail changerStatut(Long id, StatutCommande cible) {
        Commande commande = repository.verrouiller(id).orElseThrow(this::introuvable);
        if (cible == StatutCommande.ANNULEE) {
            if (!commande.getStatut().estAnnulable()) {
                throw conflit("Cette commande ne peut plus être annulée");
            }
            remettreEnStock(commande);
        } else if (cible == StatutCommande.EXPEDIEE || cible == StatutCommande.LIVREE) {
            if (!commande.getStatut().peutPasserA(cible)) {
                throw conflit("Changement de statut interdit");
            }
            Livraison livraison = repository.livraisonDe(id)
                    .orElseThrow(() -> conflit("Affectez d'abord un livreur"));
            if (cible == StatutCommande.EXPEDIEE) {
                livraison.expedier();
            } else {
                livraison.livrer();
            }
        } else {
            throw conflit("Ce statut ne se choisit pas à la main");
        }
        commande.changerStatut(cible);
        return versDetail(commande);
    }

    @PersistenceContext
    private EntityManager entityManager;

    private void creerLivraison(Commande commande, Utilisateur livreur) {
        entityManager.persist(new Livraison(commande, livreur));
    }

    private void remettreEnStock(Commande commande) {
        List<Long> ids = commande.getLignes().stream().map(l -> l.getProduit().getId()).toList();
        Map<Long, Produit> produits = produitRepository.findAllByIdInOrderById(ids).stream()
                .collect(Collectors.toMap(Produit::getId, Function.identity()));
        for (LigneCommande ligne : commande.getLignes()) {
            Produit produit = produits.get(ligne.getProduit().getId());
            produit.setStock(produit.getStock() + ligne.getQuantite());
        }
    }

    private Detail versDetail(Commande c) {
        Livraison l = repository.livraisonDe(c.getId()).orElse(null);
        return new Detail(CommandeDto.de(c), nom(c.getUtilisateur()), c.getUtilisateur().getEmail(),
                l == null ? null : l.getLivreur().getId(), l == null ? null : l.getStatut());
    }

    private String nom(Utilisateur u) {
        return u.getPrenom() + " " + u.getNom();
    }

    private ResponseStatusException introuvable() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable");
    }

    private ResponseStatusException conflit(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
