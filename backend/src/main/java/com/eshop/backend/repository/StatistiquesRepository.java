package com.eshop.backend.repository;

import com.eshop.backend.entity.Commande;
import com.eshop.backend.entity.Role;
import com.eshop.backend.entity.StatutCommande;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface StatistiquesRepository extends Repository<Commande, Long> {

    interface Mois {
        Integer getAnnee();
        Integer getMois();
        BigDecimal getTotal();
    }

    interface TopProduit {
        Long getProduitId();
        String getNom();
        Long getQuantite();
    }

    interface ParStatut {
        StatutCommande getStatut();
        Long getNombre();
    }

    @Query("select count(u) from Utilisateur u where u.role = :role")
    long compterUtilisateurs(@Param("role") Role role);

    @Query("select count(p) from Produit p where p.actif = true")
    long compterProduitsActifs();

    @Query("select year(c.dateCommande) as annee, month(c.dateCommande) as mois, sum(c.total) as total "
            + "from Commande c where c.statut in :statuts "
            + "group by year(c.dateCommande), month(c.dateCommande) "
            + "order by year(c.dateCommande), month(c.dateCommande)")
    List<Mois> chiffreAffaires(@Param("statuts") List<StatutCommande> statuts);

    @Query("select p.id as produitId, p.nom as nom, sum(l.quantite) as quantite "
            + "from LigneCommande l join l.produit p join l.commande c where c.statut in :statuts "
            + "group by p.id, p.nom order by sum(l.quantite) desc, p.id")
    List<TopProduit> meilleuresVentes(@Param("statuts") List<StatutCommande> statuts, Pageable limite);

    @Query("select c.statut as statut, count(c) as nombre from Commande c group by c.statut")
    List<ParStatut> commandesParStatut();
}
