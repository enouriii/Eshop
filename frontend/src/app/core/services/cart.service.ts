import { Injectable, computed, signal } from '@angular/core';
import { Produit } from '../models/produit.model';

export interface LignePanier {
  produit: Produit;
  quantite: number;
}

const CLE = 'eshop.panier';

@Injectable({ providedIn: 'root' })
export class CartService {
  readonly lignes = signal<LignePanier[]>(this.lire());
  readonly total = computed(() => this.lignes().reduce((s, l) => s + l.produit.prix * l.quantite, 0));
  readonly compteur = computed(() => this.lignes().reduce((s, l) => s + l.quantite, 0));

  ajouter(produit: Produit, quantite = 1): void {
    const actuelle = this.lignes().find((l) => l.produit.id === produit.id)?.quantite ?? 0;
    const voulue = Math.min(actuelle + quantite, produit.stock);
    if (voulue <= 0) return;
    const ligne = { produit, quantite: voulue };
    this.enregistrer(
      actuelle
        ? this.lignes().map((l) => (l.produit.id === produit.id ? ligne : l))
        : [...this.lignes(), ligne],
    );
  }

  changerQuantite(produitId: number, quantite: number): void {
    if (quantite <= 0) {
      this.retirer(produitId);
      return;
    }
    this.enregistrer(
      this.lignes().map((l) =>
        l.produit.id === produitId ? { ...l, quantite: Math.min(quantite, l.produit.stock) } : l,
      ),
    );
  }

  retirer(produitId: number): void {
    this.enregistrer(this.lignes().filter((l) => l.produit.id !== produitId));
  }

  vider(): void {
    this.enregistrer([]);
  }

  private enregistrer(lignes: LignePanier[]): void {
    this.lignes.set(lignes);
    try {
      localStorage.setItem(CLE, JSON.stringify(lignes));
    } catch {
      // Stockage indisponible : le panier reste en mémoire
    }
  }

  private lire(): LignePanier[] {
    try {
      const valeur = JSON.parse(localStorage.getItem(CLE) ?? '[]');
      // Ignore les lignes de test enregistrées dans l'ancien format
      return Array.isArray(valeur) ? valeur.filter((l) => l?.produit?.id && l.quantite > 0) : [];
    } catch {
      return [];
    }
  }
}
