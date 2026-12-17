package com.eshop.backend.service;

import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.entity.Categorie;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.repository.CategorieRepository;
import com.eshop.backend.repository.ProduitRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;

    public ProduitService(ProduitRepository produitRepository,
                          CategorieRepository categorieRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
    }

    @Transactional(readOnly = true)
    public List<ProduitDto> lister() {
        return produitRepository.findAll().stream().map(this::versDto).toList();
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