import { computed, effect, Injectable, signal } from '@angular/core';
import { Produit } from '../models/produit.model';

const CLE_PANIER = 'eshop.panier';

export interface LignePanier {
  produit: Produit;
  quantite: number;
}

function lireLignesStockees(): LignePanier[] {
  let valeur: string | null;
  try {
    valeur = localStorage.getItem(CLE_PANIER);
  } catch {
    return [];
  }

  if (!valeur) return [];
  try {
    const lignes: unknown = JSON.parse(valeur);
    return Array.isArray(lignes) && lignes.every(estLignePanier) ? lignes : [];
  } catch {
    return [];
  }
}

function estLignePanier(valeur: unknown): valeur is LignePanier {
  if (typeof valeur !== 'object' || valeur === null) return false;
  const ligne = valeur as Partial<LignePanier>;
  const produit = ligne.produit;
  return (
    Number.isInteger(ligne.quantite) &&
    (ligne.quantite ?? 0) > 0 &&
    typeof produit === 'object' &&
    produit !== null &&
    Number.isInteger(produit.id) &&
    typeof produit.nom === 'string' &&
    typeof produit.prix === 'number' &&
    Number.isFinite(produit.prix) &&
    typeof produit.stock === 'number' &&
    (produit.description === null || typeof produit.description === 'string') &&
    (produit.imageUrl === null || typeof produit.imageUrl === 'string') &&
    typeof produit.actif === 'boolean' &&
    Number.isInteger(produit.categorieId) &&
    typeof produit.categorieNom === 'string'
  );
}

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly lignesSignal = signal<LignePanier[]>(lireLignesStockees());

  readonly lignes = this.lignesSignal.asReadonly();
  readonly total = computed(() =>
    this.lignesSignal().reduce((somme, ligne) => somme + ligne.produit.prix * ligne.quantite, 0),
  );

  constructor() {
    effect(() => {
      try {
        localStorage.setItem(CLE_PANIER, JSON.stringify(this.lignesSignal()));
      } catch {
        // Le panier reste utilisable en mémoire si le stockage est indisponible.
      }
    });
  }

  ajouter(produit: Produit, quantite = 1): void {
    this.verifierQuantite(quantite);
    this.lignesSignal.update((lignes) => {
      const existante = lignes.find((ligne) => ligne.produit.id === produit.id);
      if (!existante) return [...lignes, { produit, quantite }];
      return lignes.map((ligne) =>
        ligne.produit.id === produit.id
          ? { produit, quantite: ligne.quantite + quantite }
          : ligne,
      );
    });
  }

  retirer(produitId: number): void {
    this.lignesSignal.update((lignes) =>
      lignes.filter((ligne) => ligne.produit.id !== produitId),
    );
  }

  changerQuantite(produitId: number, quantite: number): void {
    this.verifierQuantite(quantite);
    this.lignesSignal.update((lignes) =>
      lignes.map((ligne) =>
        ligne.produit.id === produitId ? { ...ligne, quantite } : ligne,
      ),
    );
  }

  vider(): void {
    this.lignesSignal.set([]);
  }

  private verifierQuantite(quantite: number): void {
    if (!Number.isInteger(quantite) || quantite < 1) {
      throw new RangeError('La quantité doit être un entier positif.');
    }
  }
}
