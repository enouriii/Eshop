package com.eshop.backend.config;

import com.eshop.backend.entity.Categorie;
import com.eshop.backend.entity.Produit;
import com.eshop.backend.repository.CategorieRepository;
import com.eshop.backend.repository.ProduitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Charge un catalogue de départ (5 catégories, 30 produits) au démarrage.
 * Ne fait rien si le catalogue contient déjà des produits : on peut redémarrer sans risque.
 * Désactivation : variable d'environnement SEED_ENABLED=false (propriété app.seed.enabled).
 */
@Component
public class DonneesInitiales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DonneesInitiales.class);

    /** Les images sont des fichiers du frontend Angular (dossier public/images/produits). */
    private static final String DOSSIER_IMAGES = "/images/produits/";

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;
    private final boolean actif;

    public DonneesInitiales(CategorieRepository categorieRepository,
                            ProduitRepository produitRepository,
                            @Value("${app.seed.enabled:true}") boolean actif) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
        this.actif = actif;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!actif) {
            log.info("Données initiales désactivées (app.seed.enabled=false)");
            return;
        }
        long existants = produitRepository.count();
        if (existants > 0) {
            log.info("Catalogue non vide ({} produits) : données initiales ignorées", existants);
            return;
        }

        Map<String, Categorie> categories = new LinkedHashMap<>();
        for (CategorieSeed seed : categoriesInitiales()) {
            Categorie categorie = categorieRepository.findByNom(seed.nom()).orElseGet(() -> {
                Categorie nouvelle = new Categorie();
                nouvelle.setNom(seed.nom());
                nouvelle.setDescription(seed.description());
                return categorieRepository.save(nouvelle);
            });
            categories.put(seed.nom(), categorie);
        }

        List<Produit> produits = new ArrayList<>();
        for (ProduitSeed seed : produitsInitiaux()) {
            Produit produit = new Produit();
            produit.setNom(seed.nom());
            produit.setDescription(seed.description());
            produit.setPrix(new BigDecimal(seed.prix()));
            produit.setStock(seed.stock());
            produit.setImageUrl(DOSSIER_IMAGES + seed.image() + ".svg");
            produit.setActif(true);
            produit.setCategorie(categories.get(seed.categorie()));
            produits.add(produit);
        }
        produitRepository.saveAll(produits);

        log.info("Données initiales créées : {} catégories, {} produits",
                categories.size(), produits.size());
    }

    // ---------------------------------------------------------------------------------
    // Les données
    // ---------------------------------------------------------------------------------

    public record CategorieSeed(String nom, String description) {}

    public record ProduitSeed(String nom, String description, String prix, int stock,
                              String image, String categorie) {}

    public static List<CategorieSeed> categoriesInitiales() {
        return List.of(
            new CategorieSeed("Électronique", "Audio, accessoires et objets connectés"),
            new CategorieSeed("Maison et cuisine", "Équipement et décoration pour la maison"),
            new CategorieSeed("Sport et plein air", "Fitness, entraînement et randonnée"),
            new CategorieSeed("Mode et accessoires", "Vêtements et accessoires du quotidien"),
            new CategorieSeed("Beauté et soins", "Soins du visage, des cheveux et parfums"));
    }

    public static List<ProduitSeed> produitsInitiaux() {
        return List.of(
            new ProduitSeed("Casque Bluetooth Sonic X",
                    "Casque sans fil avec réduction de bruit active, 30 heures d'autonomie.",
                    "189.00", 14, "casque-bluetooth-sonic-x", "Électronique"),
            new ProduitSeed("Lampe de bureau LED",
                    "Lampe réglable à trois températures de couleur, avec port USB.",
                    "49.90", 22, "lampe-de-bureau-led", "Maison et cuisine"),
            new ProduitSeed("Tapis de yoga antidérapant",
                    "Mousse de 6 mm, 183 x 61 cm, sangle de transport incluse.",
                    "32.00", 50, "tapis-de-yoga-antiderapant", "Sport et plein air"),
            new ProduitSeed("T-shirt en coton bio",
                    "Coupe regular en coton biologique, plusieurs tailles disponibles.",
                    "29.90", 100, "t-shirt-en-coton-bio", "Mode et accessoires"),
            new ProduitSeed("Crème hydratante visage",
                    "Texture légère pour tous les types de peau, pot de 50 ml.",
                    "24.00", 38, "creme-hydratante-visage", "Beauté et soins"),
            new ProduitSeed("Enceinte portable Boom Mini",
                    "Enceinte Bluetooth étanche IPX7, 12 heures d'autonomie.",
                    "79.90", 25, "enceinte-portable-boom-mini", "Électronique"),
            new ProduitSeed("Cafetière électrique 12 tasses",
                    "Programmable, arrêt automatique et filtre permanent.",
                    "89.00", 9, "cafetiere-electrique-12-tasses", "Maison et cuisine"),
            new ProduitSeed("Haltères réglables 2 x 5 kg",
                    "Poids en fonte à disques interchangeables.",
                    "79.00", 12, "halteres-reglables-2-x-5-kg", "Sport et plein air"),
            new ProduitSeed("Casquette ajustable",
                    "Coton brossé, fermeture réglable à l'arrière.",
                    "18.00", 55, "casquette-ajustable", "Mode et accessoires"),
            new ProduitSeed("Shampooing à l'huile d'argan",
                    "Nourrit et adoucit les cheveux, sans silicone, flacon de 250 ml.",
                    "17.50", 64, "shampooing-a-l-huile-d-argan", "Beauté et soins"),
            new ProduitSeed("Chargeur rapide USB-C 65 W",
                    "Chargeur compact pour ordinateur portable, tablette et téléphone.",
                    "59.00", 40, "chargeur-rapide-usb-c-65-w", "Électronique"),
            new ProduitSeed("Set de 6 verres à thé",
                    "Verres en verre trempé, lavables au lave-vaisselle.",
                    "24.50", 60, "set-de-6-verres-a-the", "Maison et cuisine"),
            new ProduitSeed("Ballon de football taille 5",
                    "Cousu main, adapté aux terrains synthétiques et au gazon.",
                    "38.00", 35, "ballon-de-football-taille-5", "Sport et plein air"),
            new ProduitSeed("Sac à main en cuir synthétique",
                    "Deux compartiments et bandoulière amovible.",
                    "69.00", 16, "sac-a-main-en-cuir-synthetique", "Mode et accessoires"),
            new ProduitSeed("Parfum floral 50 ml",
                    "Eau de parfum aux notes de jasmin et de musc blanc.",
                    "119.00", 11, "parfum-floral-50-ml", "Beauté et soins"),
            new ProduitSeed("Souris sans fil ergonomique",
                    "Souris silencieuse, 1600 DPI, batterie rechargeable.",
                    "35.00", 3, "souris-sans-fil-ergonomique", "Électronique"),
            new ProduitSeed("Poêle antiadhésive 28 cm",
                    "Revêtement renforcé, compatible tous feux dont l'induction.",
                    "39.00", 31, "poele-antiadhesive-28-cm", "Maison et cuisine"),
            new ProduitSeed("Gourde isotherme 750 ml",
                    "Acier inoxydable, garde le froid 24 h et le chaud 12 h.",
                    "28.50", 70, "gourde-isotherme-750-ml", "Sport et plein air"),
            new ProduitSeed("Lunettes de soleil polarisées",
                    "Protection UV400, monture légère et résistante.",
                    "45.00", 28, "lunettes-de-soleil-polarisees", "Mode et accessoires"),
            new ProduitSeed("Savon d'Alep artisanal",
                    "Savon traditionnel à l'huile d'olive et de laurier, 200 g.",
                    "9.90", 120, "savon-d-alep-artisanal", "Beauté et soins"),
            new ProduitSeed("Clavier mécanique RGB",
                    "Switchs rouges, rétroéclairage RGB, disposition AZERTY.",
                    "129.00", 0, "clavier-mecanique-rgb", "Électronique"),
            new ProduitSeed("Coussin décoratif en lin",
                    "Housse déhoussable de 45 x 45 cm, plusieurs coloris.",
                    "22.00", 45, "coussin-decoratif-en-lin", "Maison et cuisine"),
            new ProduitSeed("Corde à sauter professionnelle",
                    "Roulements à billes et câble réglable en longueur.",
                    "14.90", 80, "corde-a-sauter-professionnelle", "Sport et plein air"),
            new ProduitSeed("Écharpe en laine douce",
                    "Longue écharpe chaude, lavable en machine à 30 degrés.",
                    "34.00", 5, "echarpe-en-laine-douce", "Mode et accessoires"),
            new ProduitSeed("Huile d'argan pure 100 ml",
                    "Huile végétale pressée à froid pour la peau et les cheveux.",
                    "39.50", 20, "huile-d-argan-pure-100-ml", "Beauté et soins"),
            new ProduitSeed("Montre connectée Fit 2",
                    "Suivi d'activité, notifications et écran AMOLED de 1,4 pouce.",
                    "149.50", 18, "montre-connectee-fit-2", "Électronique"),
            new ProduitSeed("Bouilloire inox 1,7 L",
                    "Arrêt automatique à ébullition, base pivotante à 360 degrés.",
                    "54.90", 4, "bouilloire-inox-1-7-l", "Maison et cuisine"),
            new ProduitSeed("Sac à dos de randonnée 30 L",
                    "Dos ventilé, ceinture rembourrée et housse de pluie incluse.",
                    "95.00", 0, "sac-a-dos-de-randonnee-30-l", "Sport et plein air"),
            new ProduitSeed("Portefeuille compact",
                    "Plusieurs emplacements pour cartes, fermeture à bouton-pression.",
                    "26.50", 40, "portefeuille-compact", "Mode et accessoires"),
            new ProduitSeed("Brosse à cheveux démêlante",
                    "Poils souples, pour cheveux mouillés ou secs.",
                    "15.00", 2, "brosse-a-cheveux-demelante", "Beauté et soins"));
    }
}
