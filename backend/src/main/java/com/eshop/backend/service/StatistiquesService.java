package com.eshop.backend.service;

import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.StatutCommande;
import com.eshop.backend.repository.StatistiquesRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    // Seules les commandes payées comptent comme des ventes
    private static final List<StatutCommande> VENTES =
            List.of(StatutCommande.PAYEE, StatutCommande.EXPEDIEE, StatutCommande.LIVREE);

    private final StatistiquesRepository repository;

    public StatistiquesService(StatistiquesRepository repository) {
        this.repository = repository;
    }

    public Map<String, Long> totaux() {
        return Map.of("clients", repository.compterUtilisateurs(Role.CLIENT),
                "produits", repository.compterProduitsActifs());
    }

    public List<StatistiquesRepository.Mois> chiffreAffaires() {
        return repository.chiffreAffaires(VENTES);
    }

    public List<StatistiquesRepository.TopProduit> top5() {
        return repository.meilleuresVentes(VENTES, PageRequest.of(0, 5));
    }

    public Map<StatutCommande, Long> parStatut() {
        Map<StatutCommande, Long> resultat = new LinkedHashMap<>();
        for (StatutCommande statut : StatutCommande.values()) {
            resultat.put(statut, 0L);
        }
        repository.commandesParStatut().forEach(l -> resultat.put(l.getStatut(), l.getNombre()));
        return resultat;
    }
}
