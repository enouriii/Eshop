package com.eshop.backend.service;

import com.eshop.backend.dto.PageDto;
import com.eshop.backend.dto.ProduitDto;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.repository.AdminProduitRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminProduitService {

    private final AdminProduitRepository repository;

    public AdminProduitService(AdminProduitRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageDto<ProduitDto> lister(String q, int page) {
        return PageDto.de(repository.findByNomContainingIgnoreCase(q.trim(),
                PageRequest.of(Math.max(page, 0), 10, Sort.by("nom"))).map(this::versDto));
    }

    @Transactional(readOnly = true)
    public ProduitDto trouver(Long id) {
        return versDto(charger(id));
    }

    // RG09 : un produit déjà commandé (ou en favori) est désactivé, pas effacé
    @Transactional
    public boolean supprimer(Long id) {
        Produit produit = charger(id);
        if (repository.estCommande(id) || repository.estFavori(id)) {
            produit.setActif(false);
            return false;
        }
        repository.delete(produit);
        return true;
    }

    @Transactional
    public void modifierStock(Long id, int stock) {
        if (repository.changerStock(id, stock) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");
        }
    }

    private Produit charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
    }

    private ProduitDto versDto(Produit p) {
        return new ProduitDto(p.getId(), p.getNom(), p.getDescription(), p.getPrix(), p.getStock(),
                p.getImageUrl(), p.getActif(), p.getCategorie().getId(), p.getCategorie().getNom());
    }
}
