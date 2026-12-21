package com.eshop.backend.service;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.dto.ProduitFiltre;
import com.eshop.backend.entity.Categorie;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.repository.CategorieRepository;
import com.eshop.backend.repository.ProduitRepository;
import com.eshop.backend.specification.ProduitSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class ProduitService {

    private static final Set<String> TRIS_AUTORISES =
            Set.of("id", "nom", "prix", "stock", "dateCreation");
    private static final int LONGUEUR_MAX_MOT_CLE = 100;

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;

    public ProduitService(ProduitRepository produitRepository,
                          CategorieRepository categorieRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
    }

    @Transactional(readOnly = true)
    public PageDto<ProduitDto> rechercher(ProduitFiltre filtre, Pageable pageable) {
        verifierTri(pageable);
        verifierFiltre(filtre);

        Specification<Produit> specification = ProduitSpecifications.actif();

        List<String> termes = ProduitSpecifications.decouperTermes(filtre.q());
        if (!termes.isEmpty()) {
            specification = specification.and(ProduitSpecifications.motsCles(termes));
        }
        if (filtre.categorieId() != null) {
            specification = specification.and(ProduitSpecifications.categorie(filtre.categorieId()));
        }
        if (filtre.prixMin() != null) {
            specification = specification.and(ProduitSpecifications.prixMin(filtre.prixMin()));
        }
        if (filtre.prixMax() != null) {
            specification = specification.and(ProduitSpecifications.prixMax(filtre.prixMax()));
        }

        Page<Produit> page = produitRepository.findAll(specification, avecTriStable(pageable));
        return PageDto.de(page.map(this::versDto));
    }

    @Transactional(readOnly = true)
    public ProduitDto trouver(Long id) {
        return versDto(chercher(id));
    }

    @Transactional
    public ProduitDto creer(ProduitDto dto) {
        Produit produit = new Produit();
        copier(dto, produit);
        return versDto(produitRepository.save(produit));
    }

    @Transactional
    public ProduitDto modifier(Long id, ProduitDto dto) {
        Produit produit = chercher(id);
        copier(dto, produit);
        return versDto(produitRepository.save(produit));
    }

    @Transactional
    public void supprimer(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id);
        }
        produitRepository.deleteById(id);
    }

    private void verifierTri(Pageable pageable) {
        for (Sort.Order ordre : pageable.getSort()) {
            if (!TRIS_AUTORISES.contains(ordre.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Critère de tri non autorisé : " + ordre.getProperty()
                                + " (autorisés : id, nom, prix, stock, dateCreation)");
            }
        }
    }

    private void verifierFiltre(ProduitFiltre filtre) {
        if (filtre.q() != null && filtre.q().length() > LONGUEUR_MAX_MOT_CLE) {
            refuser("Le mot-clé ne doit pas dépasser " + LONGUEUR_MAX_MOT_CLE + " caractères");
        }
        if (filtre.prixMin() != null && filtre.prixMin().signum() < 0) {
            refuser("Le prix minimum ne peut pas être négatif");
        }
        if (filtre.prixMax() != null && filtre.prixMax().signum() < 0) {
            refuser("Le prix maximum ne peut pas être négatif");
        }
        if (filtre.prixMin() != null && filtre.prixMax() != null
                && filtre.prixMin().compareTo(filtre.prixMax()) > 0) {
            refuser("Le prix minimum ne peut pas dépasser le prix maximum");
        }
    }

    private void refuser(String message) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    /** Ajoute l'id comme dernier critère : deux produits au même prix gardent toujours le même ordre. */
    private Pageable avecTriStable(Pageable pageable) {
        Sort tri = pageable.getSort();
        if (tri.getOrderFor("id") == null) {
            tri = tri.and(Sort.by("id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), tri);
    }

    private Produit chercher(Long id) {
        return produitRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable : " + id));
    }

    private void copier(ProduitDto dto, Produit produit) {
        Categorie categorie = categorieRepository.findById(dto.categorieId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Catégorie introuvable : " + dto.categorieId()));
        produit.setNom(dto.nom());
        produit.setDescription(dto.description());
        produit.setPrix(dto.prix());
        produit.setStock(dto.stock());
        produit.setImageUrl(dto.imageUrl());
        if (dto.actif() != null) {
            produit.setActif(dto.actif());
        }
        produit.setCategorie(categorie);
    }

    private ProduitDto versDto(Produit p) {
        return new ProduitDto(p.getId(), p.getNom(), p.getDescription(), p.getPrix(),
                p.getStock(), p.getImageUrl(), p.getActif(),
                p.getCategorie().getId(), p.getCategorie().getNom());
    }
}