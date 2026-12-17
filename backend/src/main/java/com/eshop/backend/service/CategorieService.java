package com.eshop.backend.service;

import com.eshop.backend.dto.CategorieDto;
import com.eshop.backend.entity.Categorie;
import com.eshop.backend.repository.CategorieRepository;
import com.eshop.backend.repository.ProduitRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public CategorieService(CategorieRepository categorieRepository,
                            ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    @Transactional(readOnly = true)
    public List<CategorieDto> lister() {
        return categorieRepository.findAll().stream().map(this::versDto).toList();
    }

    @Transactional(readOnly = true)
    public CategorieDto trouver(Long id) {
        return versDto(chercher(id));
    }

    @Transactional
    public CategorieDto creer(CategorieDto dto) {
        if (categorieRepository.existsByNom(dto.nom())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une catégorie porte déjà ce nom : " + dto.nom());
        }
        Categorie categorie = new Categorie();
        categorie.setNom(dto.nom());
        categorie.setDescription(dto.description());
        return versDto(categorieRepository.save(categorie));
    }

    @Transactional
    public CategorieDto modifier(Long id, CategorieDto dto) {
        Categorie categorie = chercher(id);
        if (!categorie.getNom().equals(dto.nom()) && categorieRepository.existsByNom(dto.nom())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une catégorie porte déjà ce nom : " + dto.nom());
        }
        categorie.setNom(dto.nom());
        categorie.setDescription(dto.description());
        return versDto(categorieRepository.save(categorie));
    }

    @Transactional
    public void supprimer(Long id) {
        chercher(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer : cette catégorie contient des produits");
        }
        categorieRepository.deleteById(id);
    }

    private Categorie chercher(Long id) {
        return categorieRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable : " + id));
    }

    private CategorieDto versDto(Categorie c) {
        return new CategorieDto(c.getId(), c.getNom(), c.getDescription());
    }
}