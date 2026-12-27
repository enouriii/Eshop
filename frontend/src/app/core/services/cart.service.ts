import { Injectable, computed, signal } from '@angular/core';

export interface LignePanier {
  produitId: number;
  nom: string;
  prix: number;
  quantite: number;
}

const CLE = 'eshop.panier';

@Injectable({ providedIn: 'root' })
export class CartService {
  readonly lignes = signal<LignePanier[]>(this.lire());
  readonly total = computed(() => this.lignes().reduce((s, l) => s + l.prix * l.quantite, 0));

  vider(): void {
    this.lignes.set([]);
    localStorage.removeItem(CLE);
  }

  private lire(): LignePanier[] {
    try {
      const valeur = JSON.parse(localStorage.getItem(CLE) ?? '[]');
      return Array.isArray(valeur) ? valeur : [];
    } catch {
      return [];
    }
  }
}
